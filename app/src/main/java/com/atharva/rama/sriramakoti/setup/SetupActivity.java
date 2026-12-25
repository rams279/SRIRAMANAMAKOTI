package com.atharva.rama.sriramakoti.setup;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.capture.CaptureActivity;
import com.atharva.rama.sriramakoti.common.ScreenInsets;
import com.atharva.rama.sriramakoti.prefs.AppSettings;
import com.atharva.rama.sriramakoti.recognition.HandwritingModels;
import com.atharva.rama.sriramakoti.recognition.PhraseCatalog;
import com.atharva.rama.sriramakoti.settings.JapaChoices;

import java.util.Locale;
import java.util.Set;

/**
 * Shown once, before the first writing: choose the language and the japa names to count.
 */
public class SetupActivity extends AppCompatActivity implements JapaChoices.Listener {

    private AppSettings settings;
    private JapaChoices choices;
    private Button continueButton;
    private Button skipButton;
    private View progress;
    private TextView status;
    private boolean leaving;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        ScreenInsets.applyTo(findViewById(R.id.setupRoot));
        setTitle(R.string.setup_title);

        settings = AppSettings.getInstance(this);
        PhraseCatalog catalog = PhraseCatalog.getInstance(this);
        String stored = settings.getLanguageTag();
        String initial = stored != null ? stored : Locale.getDefault().toLanguageTag();
        choices = new JapaChoices(findViewById(R.id.japaChoices), catalog,
                catalog.supportedLanguageTag(initial), settings.getEnabledNameIds(), this);

        progress = findViewById(R.id.setupProgress);
        status = findViewById(R.id.setupStatus);
        continueButton = findViewById(R.id.setupContinueButton);
        continueButton.setOnClickListener(v -> saveAndDownload());
        skipButton = findViewById(R.id.setupSkipButton);
        skipButton.setOnClickListener(v -> openCapture());
    }

    @Override
    public void onLanguageChanged(String languageTag) {
        settings.setLanguageTag(languageTag);
        showIdle("");
    }

    @Override
    public boolean onNamesChanged(Set<String> enabledIds) {
        // All may be off while choosing; Continue needs at least one.
        continueButton.setEnabled(settings.setEnabledNameIds(enabledIds));
        return true;
    }

    private void saveAndDownload() {
        String tag = choices.getLanguageTag();
        settings.setLanguageTag(tag);
        settings.setEnabledNameIds(choices.getEnabledIds());
        settings.setSetupComplete();

        continueButton.setEnabled(false);
        progress.setVisibility(View.VISIBLE);
        status.setText(R.string.setup_downloading);
        // Offline, the download can wait forever, so there is always a way on.
        skipButton.setVisibility(View.VISIBLE);
        HandwritingModels.download(tag, error -> {
            if (isDestroyed() || !tag.equals(choices.getLanguageTag())) {
                return;
            }
            if (error == null) {
                openCapture();
            } else {
                showIdle(getString(R.string.setup_download_failed));
                continueButton.setText(R.string.setup_retry);
                skipButton.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showIdle(String message) {
        progress.setVisibility(View.GONE);
        skipButton.setVisibility(View.GONE);
        status.setText(message);
        continueButton.setText(R.string.setup_continue);
        continueButton.setEnabled(!choices.getEnabledIds().isEmpty());
    }

    private void openCapture() {
        if (leaving) {
            return;
        }
        leaving = true;
        startActivity(new Intent(this, CaptureActivity.class));
        finish();
    }
}
