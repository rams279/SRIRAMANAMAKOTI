package com.atharva.rama.sriramakoti.capture;

import android.content.Context;
import android.util.Log;

import com.atharva.rama.sriramakoti.common.AppConstants;
import com.atharva.rama.sriramakoti.prefs.AppSettings;
import com.atharva.rama.sriramakoti.progress.ProgressCounter;
import com.atharva.rama.sriramakoti.recognition.InkRecognizer;
import com.atharva.rama.sriramakoti.recognition.PhraseCatalog;
import com.atharva.rama.sriramakoti.recognition.PhraseMatcher;
import com.atharva.rama.sriramakoti.storage.PngStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Recognizes, counts and optionally stores copied drawings, one save at a time.
 *
 * <p>Outlives the capture screen until its queue is empty, so a save still counts when the user
 * leaves right after tapping Save. Use from the main thread.
 */
final class SaveSession {

    interface Listener {
        /** One entry per drawn slate, in slate order. */
        void onSaveFinished(List<SlateResult> results);

        void onImageSaveFailed();
    }

    /**
     * ML Kit expects a single line of text. A slate is tall enough for two lines, so half its
     * height is the estimate for one.
     */
    private static final float LINE_HEIGHT_FRACTION = 0.5f;

    private final Context appContext;
    private final AppSettings settings;
    private final ProgressCounter counter;
    private final PhraseCatalog catalog;
    private final PhraseMatcher matcher;
    private final InkRecognizer recognizer = new InkRecognizer();
    private final SaveQueue<Job> queue = new SaveQueue<>(this::process);
    private Listener listener;

    SaveSession(Context context, Listener listener) {
        appContext = context.getApplicationContext();
        settings = AppSettings.getInstance(appContext);
        counter = ProgressCounter.getInstance(appContext);
        catalog = PhraseCatalog.getInstance(appContext);
        matcher = new PhraseMatcher(catalog);
        this.listener = listener;
    }

    String languageTag() {
        return catalog.supportedLanguageTag(settings.getLanguageTag());
    }

    /** Opens the recognizer of the chosen language; reports false if it is not downloaded. */
    void prepare(InkRecognizer.OpenCallback callback) {
        recognizer.openIfDownloaded(languageTag(), callback);
    }

    /** Queues copies of the drawings. Call only after {@link #prepare} reported true. */
    void save(List<SlateSnapshot> slates) {
        queue.add(new Job(slates, languageTag(), settings.getEnabledNameIds(), settings.isSavePngEnabled()));
    }

    /** Stops screen updates now, and frees the recognizer after the waiting saves. */
    void release() {
        listener = null;
        queue.whenIdle(recognizer::close);
    }

    private void process(Job job, Runnable done) {
        processSlate(job, 0, new ArrayList<>(), done);
    }

    private void processSlate(Job job, int index, List<SlateResult> results, Runnable done) {
        if (index == job.slates.size()) {
            if (listener != null) {
                listener.onSaveFinished(results);
            }
            done.run();
            return;
        }
        SlateSnapshot slate = job.slates.get(index);
        recognizer.recognize(job.languageTag, slate.ink, slate.width, slate.height * LINE_HEIGHT_FRACTION,
                new InkRecognizer.RecognitionCallback() {
                    @Override
                    public void onSuccess(List<String> candidates) {
                        finish(SlateResult.decide(
                                slate.slateNumber, candidates, matcher, job.enabledNameIds));
                    }

                    @Override
                    public void onFailure(Exception error) {
                        Log.e(AppConstants.LOG_TAG, "Recognition failed", error);
                        finish(SlateResult.failed(slate.slateNumber));
                    }

                    private void finish(SlateResult result) {
                        if (result.kind == SlateResult.Kind.COUNTED) {
                            count(job, slate, result.phrase.id);
                        }
                        results.add(result);
                        processSlate(job, index + 1, results, done);
                    }
                });
    }

    private void count(Job job, SlateSnapshot slate, String nameId) {
        counter.addOne(nameId);
        settings.setLastCountedNameId(nameId);
        if (job.savePng) {
            PngStore.getInstance(appContext).save(slate::renderForSaving, saved -> {
                if (!saved && listener != null) {
                    listener.onImageSaveFailed();
                }
            });
        }
    }

    /** The drawings of one Save, with the settings that applied when Save was tapped. */
    private static final class Job {
        final List<SlateSnapshot> slates;
        final String languageTag;
        final Set<String> enabledNameIds;
        final boolean savePng;

        Job(List<SlateSnapshot> slates, String languageTag, Set<String> enabledNameIds, boolean savePng) {
            this.slates = slates;
            this.languageTag = languageTag;
            this.enabledNameIds = enabledNameIds;
            this.savePng = savePng;
        }
    }
}
