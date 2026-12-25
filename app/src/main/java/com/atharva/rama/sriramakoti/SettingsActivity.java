package com.atharva.rama.sriramakoti;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private UserPreferences preferences;
    private NaamCatalog catalog;
    private InkRecognitionService recognitionService;
    private List<NaamCatalog.Phrase> phrases;
    private List<NaamCatalog.Language> languages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferences = UserPreferences.getInstance(this);
        catalog = NaamCatalog.getInstance(this);
        recognitionService = new InkRecognitionService(this);
        phrases = catalog.getPhrases();
        languages = catalog.getLanguages();

        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setTitle(R.string.settings);
        }

        Spinner targetSpinner = findViewById(R.id.settingsTargetSpinner);
        Spinner languageSpinner = findViewById(R.id.settingsLanguageSpinner);
        SwitchCompat pngSwitch = findViewById(R.id.settingsSavePngSwitch);
        Button downloadButton = findViewById(R.id.settingsDownloadModelButton);
        TextView modelStatus = findViewById(R.id.settingsModelStatus);

        List<String> phraseLabels = new ArrayList<>();
        for (NaamCatalog.Phrase p : phrases) {
            phraseLabels.add(p.displayEn);
        }
        targetSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, phraseLabels));

        List<String> langLabels = new ArrayList<>();
        for (NaamCatalog.Language l : languages) {
            langLabels.add(l.label);
        }
        languageSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, langLabels));

        selectSpinnerByPhraseId(targetSpinner);
        selectSpinnerByLanguageTag(languageSpinner);
        pngSwitch.setChecked(preferences.isSavePngEnabled());

        targetSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                preferences.setTargetPhraseId(phrases.get(position).id);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                preferences.setRecognitionLanguageTag(languages.get(position).tag);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        pngSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                preferences.setSavePngEnabled(isChecked));

        downloadButton.setOnClickListener(v -> {
            modelStatus.setText(R.string.settings_model_downloading);
            String tag = preferences.getRecognitionLanguageTag();
            recognitionService.ensureModel(tag, (ready, error) -> runOnUiThread(() -> {
                if (ready) {
                    modelStatus.setText(R.string.settings_model_ready);
                } else {
                    modelStatus.setText(getString(R.string.settings_model_failed, error != null ? error.getMessage() : ""));
                }
            }));
        });
    }

    private void selectSpinnerByPhraseId(Spinner spinner) {
        String id = preferences.getTargetPhraseId();
        for (int i = 0; i < phrases.size(); i++) {
            if (phrases.get(i).id.equals(id)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void selectSpinnerByLanguageTag(Spinner spinner) {
        String tag = preferences.getRecognitionLanguageTag();
        for (int i = 0; i < languages.size(); i++) {
            if (languages.get(i).tag.equals(tag)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}