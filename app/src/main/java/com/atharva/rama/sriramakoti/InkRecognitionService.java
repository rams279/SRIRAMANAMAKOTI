package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.mlkit.common.MlKitException;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.DigitalInkRecognition;
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier;
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer;
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions;
import com.google.mlkit.vision.digitalink.Ink;
import com.google.mlkit.vision.digitalink.RecognitionCandidate;
import com.google.mlkit.vision.digitalink.RecognitionResult;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Wraps ML Kit digital ink recognition and model download.
 */
public final class InkRecognitionService {

    public interface RecognitionCallback {
        void onSuccess(List<String> candidates);

        void onFailure(Exception error);
    }

    public interface ModelCallback {
        void onComplete(boolean ready, Exception error);
    }

    private final AtomicReference<String> activeModelTag = new AtomicReference<>("");
    private DigitalInkRecognizer recognizer;

    public InkRecognitionService(Context context) {
        // context reserved for future use
    }

    public void ensureModel(@NonNull String languageTag, ModelCallback callback) {
        try {
            DigitalInkRecognitionModelIdentifier id =
                    DigitalInkRecognitionModelIdentifier.fromLanguageTag(languageTag);
            if (id == null) {
                callback.onComplete(false, new IllegalArgumentException("Unknown language: " + languageTag));
                return;
            }
            DigitalInkRecognitionModel model = DigitalInkRecognitionModel.builder(id).build();
            RemoteModelManager manager = RemoteModelManager.getInstance();
            manager.isModelDownloaded(model).addOnSuccessListener(downloaded -> {
                if (downloaded) {
                    initRecognizer(languageTag, model);
                    callback.onComplete(true, null);
                } else {
                    manager.download(model, new DownloadConditions.Builder().build())
                            .addOnSuccessListener(unused -> {
                                initRecognizer(languageTag, model);
                                callback.onComplete(true, null);
                            })
                            .addOnFailureListener(e -> callback.onComplete(false, e));
                }
            }).addOnFailureListener(e -> callback.onComplete(false, e));
        } catch (MlKitException e) {
            callback.onComplete(false, e);
        }
    }

    private synchronized void initRecognizer(String languageTag, DigitalInkRecognitionModel model) {
        if (languageTag.equals(activeModelTag.get()) && recognizer != null) {
            return;
        }
        if (recognizer != null) {
            recognizer.close();
        }
        DigitalInkRecognizerOptions options =
                new DigitalInkRecognizerOptions.Builder(model).build();
        recognizer = DigitalInkRecognition.getClient(options);
        activeModelTag.set(languageTag);
    }

    public void recognize(Ink ink, RecognitionCallback callback) {
        DigitalInkRecognizer current = recognizer;
        if (current == null) {
            callback.onFailure(new IllegalStateException("Recognition model not ready"));
            return;
        }
        if (ink == null || ink.getStrokes().isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }
        current.recognize(ink)
                .addOnSuccessListener(result -> callback.onSuccess(extractCandidates(result)))
                .addOnFailureListener(callback::onFailure);
    }

    private static List<String> extractCandidates(RecognitionResult result) {
        List<String> texts = new ArrayList<>();
        if (result != null) {
            for (RecognitionCandidate c : result.getCandidates()) {
                texts.add(c.getText());
            }
        }
        return texts;
    }
}