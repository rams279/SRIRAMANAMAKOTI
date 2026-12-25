package com.atharva.rama.sriramakoti.recognition;

import com.google.mlkit.vision.digitalink.common.RecognitionCandidate;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizer;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions;
import com.google.mlkit.vision.digitalink.recognition.Ink;
import com.google.mlkit.vision.digitalink.recognition.RecognitionContext;
import com.google.mlkit.vision.digitalink.recognition.WritingArea;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads ink with on-device models that are already downloaded. Use from the main thread only;
 * callbacks arrive there too.
 *
 * <p>Recognizers stay open per language until {@link #close()}, because a queued save may still
 * need the previous language after the user has switched.
 */
public final class InkRecognizer {

    public interface OpenCallback {
        /** @param ready false when the model of the language is not downloaded */
        void onResult(boolean ready);
    }

    public interface RecognitionCallback {
        void onSuccess(List<String> candidates);

        void onFailure(Exception error);
    }

    private final Map<String, DigitalInkRecognizer> openRecognizers = new HashMap<>();
    private boolean closed;

    public boolean isReady(String languageTag) {
        return openRecognizers.containsKey(languageTag);
    }

    /** Opens the recognizer of a language if its model is downloaded. Never starts a download. */
    public void openIfDownloaded(String languageTag, OpenCallback callback) {
        if (isReady(languageTag)) {
            callback.onResult(true);
            return;
        }
        HandwritingModels.isDownloaded(languageTag, downloaded -> {
            if (closed || !downloaded) {
                callback.onResult(false);
                return;
            }
            if (!isReady(languageTag)) {
                DigitalInkRecognitionModel model = HandwritingModels.modelFor(languageTag);
                openRecognizers.put(languageTag, DigitalInkRecognition.getClient(
                        DigitalInkRecognizerOptions.builder(model).build()));
            }
            callback.onResult(true);
        });
    }

    /**
     * @param areaWidth  width of the writing area, in the units of the ink
     * @param lineHeight estimated height of one line of writing, in the units of the ink
     */
    public void recognize(String languageTag, Ink ink, float areaWidth, float lineHeight,
                          RecognitionCallback callback) {
        DigitalInkRecognizer recognizer = openRecognizers.get(languageTag);
        if (recognizer == null) {
            callback.onFailure(new IllegalStateException("Recognizer not open: " + languageTag));
            return;
        }
        RecognitionContext context = RecognitionContext.builder()
                .setPreContext("")
                .setWritingArea(new WritingArea(areaWidth, lineHeight))
                .build();
        recognizer.recognize(ink, context)
                .addOnSuccessListener(result -> {
                    List<String> texts = new ArrayList<>();
                    for (RecognitionCandidate candidate : result.getCandidates()) {
                        texts.add(candidate.getText());
                    }
                    callback.onSuccess(texts);
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void close() {
        closed = true;
        for (DigitalInkRecognizer recognizer : openRecognizers.values()) {
            recognizer.close();
        }
        openRecognizers.clear();
    }
}
