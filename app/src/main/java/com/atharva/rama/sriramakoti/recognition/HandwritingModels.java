package com.atharva.rama.sriramakoti.recognition;

import com.google.mlkit.common.MlKitException;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier;

/**
 * Checks and downloads the handwriting model of a language. Callbacks arrive on the main thread.
 */
public final class HandwritingModels {

    public interface CheckCallback {
        void onResult(boolean downloaded);
    }

    public interface DownloadCallback {
        /** @param error null when the model is ready to use */
        void onFinished(Exception error);
    }

    private HandwritingModels() {
    }

    public static void isDownloaded(String languageTag, CheckCallback callback) {
        DigitalInkRecognitionModel model = modelFor(languageTag);
        if (model == null) {
            callback.onResult(false);
            return;
        }
        RemoteModelManager.getInstance().isModelDownloaded(model)
                .addOnSuccessListener(callback::onResult)
                .addOnFailureListener(e -> callback.onResult(false));
    }

    /**
     * Downloads the model, or reports success at once if it is already here. While the phone is
     * offline this may stay pending, so never make the user wait for it without a way out.
     */
    public static void download(String languageTag, DownloadCallback callback) {
        DigitalInkRecognitionModel model = modelFor(languageTag);
        if (model == null) {
            callback.onFinished(new IllegalArgumentException("Unsupported language: " + languageTag));
            return;
        }
        RemoteModelManager.getInstance().download(model, new DownloadConditions.Builder().build())
                .addOnSuccessListener(unused -> callback.onFinished(null))
                .addOnFailureListener(callback::onFinished);
    }

    /** Returns null when ML Kit has no model for the tag. */
    static DigitalInkRecognitionModel modelFor(String languageTag) {
        try {
            DigitalInkRecognitionModelIdentifier id =
                    DigitalInkRecognitionModelIdentifier.fromLanguageTag(languageTag);
            return id == null ? null : DigitalInkRecognitionModel.builder(id).build();
        } catch (MlKitException e) {
            return null;
        }
    }
}
