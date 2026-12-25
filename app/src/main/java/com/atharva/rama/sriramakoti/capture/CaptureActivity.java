package com.atharva.rama.sriramakoti.capture;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.common.AppConstants;
import com.atharva.rama.sriramakoti.common.ScreenInsets;
import com.atharva.rama.sriramakoti.gallery.GalleryGridActivity;
import com.atharva.rama.sriramakoti.gallery.GalleryRecyclerActivity;
import com.atharva.rama.sriramakoti.prefs.AppSettings;
import com.atharva.rama.sriramakoti.print.PrintCoordinator;
import com.atharva.rama.sriramakoti.progress.ProgressCounter;
import com.atharva.rama.sriramakoti.progress.ProgressLabel;
import com.atharva.rama.sriramakoti.recognition.HandwritingModels;
import com.atharva.rama.sriramakoti.recognition.PhraseCatalog;
import com.atharva.rama.sriramakoti.settings.SettingsActivity;
import com.atharva.rama.sriramakoti.storage.PngStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The writing screen: two slates, the running total, and Save.
 */
public class CaptureActivity extends AppCompatActivity implements SaveSession.Listener {

    private AppSettings settings;
    private ProgressCounter counter;
    private PhraseCatalog catalog;
    private SaveSession session;
    private DrawingSlateView slate1;
    private DrawingSlateView slate2;
    private TextView countView;
    private TextView statusView;
    private boolean openingModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_capture_sri_rama);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        ScreenInsets.applyTo(findViewById(R.id.mainLayout));

        settings = AppSettings.getInstance(this);
        counter = ProgressCounter.getInstance(this);
        catalog = PhraseCatalog.getInstance(this);
        counter.importOldTotal(settings.getOldTargetNameId(),
                () -> PngStore.getInstance(this).countSavedImages());
        settings.removeOldTarget();
        session = new SaveSession(this, this);

        countView = findViewById(R.id.countView);
        countView.setOnClickListener(v -> showAllTotals());
        statusView = findViewById(R.id.statusView);
        slate1 = addSlate(R.id.linearLayout1);
        slate2 = addSlate(R.id.linearLayout2);
    }

    private DrawingSlateView addSlate(int containerId) {
        DrawingSlateView slate = new DrawingSlateView(this, null);
        ViewGroup container = findViewById(containerId);
        ScreenInsets.keepClearOfBackSwipe(container);
        container.addView(slate, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        return slate;
    }

    @Override
    protected void onResume() {
        super.onResume();
        invalidateOptionsMenu();
        showCurrentTotal();
        session.prepare(ready -> {
            if (!ready) {
                downloadModel();
            }
        });
    }

    @Override
    protected void onDestroy() {
        session.release();
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.activity_capture_srirama_action_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean png = settings.isSavePngEnabled();
        menu.findItem(R.id.capture_srirama_action_menu_view).setVisible(png);
        menu.findItem(R.id.capture_srirama_action_menu_view2).setVisible(png);
        menu.findItem(R.id.capture_srirama_action_menu_print).setVisible(png);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.capture_srirama_action_menu_clear) {
            clearSlates();
            showStatus(getString(R.string.cleared_toast));
        } else if (id == R.id.capture_srirama_action_menu_save) {
            onSave();
        } else if (id == R.id.capture_srirama_action_menu_view) {
            startActivity(new Intent(this, GalleryGridActivity.class));
        } else if (id == R.id.capture_srirama_action_menu_view2) {
            startActivity(new Intent(this, GalleryRecyclerActivity.class));
        } else if (id == R.id.capture_srirama_action_menu_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.capture_srirama_action_menu_print) {
            PrintCoordinator.offerPrint(this);
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void onSave() {
        if (openingModel) {
            return;
        }
        if (!slate1.hasInk() && !slate2.hasInk()) {
            showStatus(getString(R.string.save_prompt));
            return;
        }
        openingModel = true;
        session.prepare(ready -> {
            openingModel = false;
            if (isDestroyed()) {
                return;
            }
            if (ready) {
                queueAndClear();
            } else {
                // The drawing stays on the slate until it can be recognized.
                showStatus(getString(R.string.recognition_model_not_ready));
                downloadModel();
            }
        });
    }

    private void queueAndClear() {
        List<SlateSnapshot> slates = new ArrayList<>(2);
        if (slate1.hasInk()) {
            slates.add(slate1.snapshot(1));
        }
        if (slate2.hasInk()) {
            slates.add(slate2.snapshot(2));
        }
        if (slates.isEmpty()) {
            return;
        }
        clearSlates();
        showStatus(getString(R.string.save_recognizing));
        session.save(slates);
    }

    private void clearSlates() {
        slate1.clear();
        slate2.clear();
    }

    /** Resumes a download the user skipped or lost during setup. */
    private void downloadModel() {
        HandwritingModels.download(session.languageTag(), error -> {
            if (!isDestroyed()) {
                showStatus(getString(error == null
                        ? R.string.settings_model_ready : R.string.recognition_model_not_ready));
            }
        });
    }

    @Override
    public void onSaveFinished(List<SlateResult> results) {
        StringBuilder message = new StringBuilder();
        for (SlateResult result : results) {
            if (message.length() > 0) {
                message.append('\n');
            }
            message.append(describe(result));
        }
        showStatus(message);
        showCurrentTotal();
    }

    @Override
    public void onImageSaveFailed() {
        showStatus(getString(R.string.save_failed));
    }

    private String describe(SlateResult result) {
        switch (result.kind) {
            case COUNTED:
                return getString(R.string.slate_counted, result.slateNumber, result.phrase.displayEn);
            case SWITCHED_OFF:
                return getString(R.string.slate_name_off, result.slateNumber, result.phrase.displayEn);
            case NOT_RECOGNIZED:
                return result.recognizedText.isEmpty()
                        ? getString(R.string.slate_unreadable, result.slateNumber)
                        : getString(R.string.slate_no_match, result.slateNumber, result.recognizedText);
            default:
                return getString(R.string.slate_failed, result.slateNumber);
        }
    }

    private void showStatus(CharSequence text) {
        statusView.setText(text);
    }

    /** Shows the last counted name while it is switched on, otherwise the first one that is. */
    private void showCurrentTotal() {
        Set<String> enabled = settings.getEnabledNameIds();
        PhraseCatalog.Phrase shown = null;
        for (PhraseCatalog.Phrase phrase : catalog.getPhrases()) {
            if (enabled.contains(phrase.id)
                    && (shown == null || phrase.id.equals(settings.getLastCountedNameId()))) {
                shown = phrase;
            }
        }
        if (shown != null) {
            countView.setText(totalOf(shown));
        }
    }

    private void showAllTotals() {
        Set<String> enabled = settings.getEnabledNameIds();
        List<String> lines = new ArrayList<>();
        for (PhraseCatalog.Phrase phrase : catalog.getPhrases()) {
            if (enabled.contains(phrase.id) || counter.getTotal(phrase.id) > 0) {
                lines.add(totalOf(phrase));
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.all_totals_title)
                .setItems(lines.toArray(new String[0]), null)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private String totalOf(PhraseCatalog.Phrase phrase) {
        return ProgressLabel.format(
                phrase.displayEn, counter.getTotal(phrase.id), AppConstants.KOTI_GOAL);
    }
}
