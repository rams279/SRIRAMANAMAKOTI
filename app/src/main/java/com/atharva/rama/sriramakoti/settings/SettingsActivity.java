package com.atharva.rama.sriramakoti.settings;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.common.ScreenInsets;
import com.atharva.rama.sriramakoti.prefs.AppSettings;
import com.atharva.rama.sriramakoti.recognition.HandwritingModels;
import com.atharva.rama.sriramakoti.recognition.PhraseCatalog;

import java.util.Set;

public class SettingsActivity extends AppCompatActivity implements JapaChoices.Listener {

    private AppSettings settings;
    private JapaChoices choices;
    private TextView modelStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        ScreenInsets.applyTo(findViewById(R.id.settingsRoot));
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setTitle(R.string.settings);
        }

        settings = AppSettings.getInstance(this);
        PhraseCatalog catalog = PhraseCatalog.getInstance(this);
        choices = new JapaChoices(findViewById(R.id.japaChoices), catalog,
                catalog.supportedLanguageTag(settings.getLanguageTag()),
                settings.getEnabledNameIds(), this);

        SwitchCompat pngSwitch = findViewById(R.id.settingsSavePngSwitch);
        pngSwitch.setChecked(settings.isSavePngEnabled());
        pngSwitch.setOnCheckedChangeListener((button, checked) -> settings.setSavePngEnabled(checked));

        modelStatus = findViewById(R.id.settingsModelStatus);
        findViewById(R.id.settingsDownloadModelButton).setOnClickListener(v -> downloadModel());
        String tag = choices.getLanguageTag();
        HandwritingModels.isDownloaded(tag, downloaded -> showModelStatus(tag, getString(
                downloaded ? R.string.settings_model_ready : R.string.settings_model_missing)));
    }

    @Override
    public void onLanguageChanged(String languageTag) {
        settings.setLanguageTag(languageTag);
        downloadModel();
    }

    @Override
    public boolean onNamesChanged(Set<String> enabledIds) {
        if (settings.setEnabledNameIds(enabledIds)) {
            return true;
        }
        Toast.makeText(this, R.string.keep_one_name_on, Toast.LENGTH_SHORT).show();
        return false;
    }

    private void downloadModel() {
        String tag = choices.getLanguageTag();
        showModelStatus(tag, getString(R.string.settings_model_downloading));
        HandwritingModels.download(tag, error -> showModelStatus(tag, error == null
                ? getString(R.string.settings_model_ready)
                : getString(R.string.settings_model_failed, error.getMessage())));
    }

    /** Ignores answers about a language that is no longer selected. */
    private void showModelStatus(String languageTag, String text) {
        if (!isDestroyed() && languageTag.equals(choices.getLanguageTag())) {
            modelStatus.setText(text);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
