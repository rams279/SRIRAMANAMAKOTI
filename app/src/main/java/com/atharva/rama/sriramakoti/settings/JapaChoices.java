package com.atharva.rama.sriramakoti.settings;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.widget.SwitchCompat;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.recognition.PhraseCatalog;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Binds {@code view_japa_choices.xml}: the language dropdown and one toggle per japa name.
 * Shared by the first-run setup and Settings.
 */
public final class JapaChoices {

    public interface Listener {
        /** Called only for a real change, not for the initial selection. */
        void onLanguageChanged(String languageTag);

        /**
         * @param enabledIds the names that are on; may be empty
         * @return false to refuse the change and switch the toggle back
         */
        boolean onNamesChanged(Set<String> enabledIds);
    }

    private final List<PhraseCatalog.Language> languages;
    private final Set<String> enabledIds;
    private final Listener listener;
    private String languageTag;

    public JapaChoices(View root, PhraseCatalog catalog, String languageTag, Set<String> enabledIds,
                       Listener listener) {
        this.languages = catalog.getLanguages();
        this.languageTag = languageTag;
        this.enabledIds = new LinkedHashSet<>(enabledIds);
        this.listener = listener;
        bindLanguages(root.findViewById(R.id.japaLanguageSpinner));
        bindNames(root.findViewById(R.id.japaNameToggles), catalog.getPhrases());
    }

    public String getLanguageTag() {
        return languageTag;
    }

    public Set<String> getEnabledIds() {
        return new LinkedHashSet<>(enabledIds);
    }

    private void bindLanguages(Spinner spinner) {
        List<String> labels = new ArrayList<>();
        int selected = 0;
        for (int i = 0; i < languages.size(); i++) {
            labels.add(languages.get(i).label);
            if (languages.get(i).tag.equals(languageTag)) {
                selected = i;
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                spinner.getContext(), android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(selected);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String tag = languages.get(position).tag;
                if (!tag.equals(languageTag)) {
                    languageTag = tag;
                    listener.onLanguageChanged(tag);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void bindNames(ViewGroup container, List<PhraseCatalog.Phrase> phrases) {
        Context context = container.getContext();
        int minHeight = context.getResources().getDimensionPixelSize(R.dimen.toggle_min_height);
        for (PhraseCatalog.Phrase phrase : phrases) {
            SwitchCompat toggle = new SwitchCompat(context);
            toggle.setText(phrase.displayEn);
            toggle.setMinHeight(minHeight);
            toggle.setChecked(enabledIds.contains(phrase.id));
            toggle.setOnCheckedChangeListener((button, on) -> {
                if (on == enabledIds.contains(phrase.id)) {
                    return;
                }
                setEnabled(phrase.id, on);
                if (!listener.onNamesChanged(getEnabledIds())) {
                    setEnabled(phrase.id, !on);
                    button.setChecked(!on);
                }
            });
            container.addView(toggle, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void setEnabled(String id, boolean on) {
        if (on) {
            enabledIds.add(id);
        } else {
            enabledIds.remove(id);
        }
    }
}
