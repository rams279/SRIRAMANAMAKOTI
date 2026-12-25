package com.atharva.rama.sriramakoti;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.digitalink.Ink;

import java.util.List;

public class CaptureSriRama extends AppCompatActivity {

    private LinearLayout writeSriRamaLinearView1;
    private LinearLayout writeSriRamaLinearView2;
    private SriramaUtility sriramaUtility;
    private CounterStore counterStore;
    private UserPreferences userPreferences;
    private NaamMatcher naamMatcher;
    private InkRecognitionService recognitionService;
    private DrawingSlateView slate1;
    private DrawingSlateView slate2;
    private boolean saveInProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_capture_sri_rama);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        sriramaUtility = SriramaUtility.getInstance(getApplicationContext());
        counterStore = CounterStore.getInstance(this);
        counterStore.importFromPngCountIfNeeded(this);
        userPreferences = UserPreferences.getInstance(this);
        naamMatcher = new NaamMatcher(NaamCatalog.getInstance(this));
        recognitionService = new InkRecognitionService(this);

        sriramaUtility.ensureStorageReady();

        writeSriRamaLinearView1 = findViewById(R.id.linearLayout1);
        writeSriRamaLinearView2 = findViewById(R.id.linearLayout2);
        initializeSriRamaSlates();

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(true);
        }
    }

    private void initializeSriRamaSlates() {
        slate1 = new DrawingSlateView(this, null);
        slate1.bindStorage(sriramaUtility);
        writeSriRamaLinearView1.addView(
                slate1, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        slate2 = new DrawingSlateView(this, null);
        slate2.bindStorage(sriramaUtility);
        writeSriRamaLinearView2.addView(
                slate2, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.activity_capture_srirama_action_menu, menu);
        MenuItem printItem = menu.findItem(R.id.capture_srirama_action_menu_print);
        if (printItem != null) {
            printItem.setVisible(userPreferences.isSavePngEnabled());
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem view1 = menu.findItem(R.id.capture_srirama_action_menu_view);
        MenuItem view2 = menu.findItem(R.id.capture_srirama_action_menu_view2);
        boolean png = userPreferences.isSavePngEnabled();
        if (view1 != null) {
            view1.setVisible(png);
        }
        if (view2 != null) {
            view2.setVisible(png);
        }
        MenuItem printItem = menu.findItem(R.id.capture_srirama_action_menu_print);
        if (printItem != null) {
            printItem.setVisible(png);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.capture_srirama_action_menu_clear) {
            onClear();
            Toast.makeText(getApplicationContext(), R.string.cleared_toast, Toast.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.capture_srirama_action_menu_save) {
            onSave();
            return true;
        }
        if (id == R.id.capture_srirama_action_menu_view) {
            openViewersGate(ViewNamaActivity.class);
            return true;
        }
        if (id == R.id.capture_srirama_action_menu_view2) {
            openViewersGate(ViewNamaRecyclerScrollingActivity.class);
            return true;
        }
        if (id == R.id.capture_srirama_action_menu_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.capture_srirama_action_menu_print) {
            NamaPrintHelper.offerPrint(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openViewersGate(Class<?> activityClass) {
        if (!userPreferences.isSavePngEnabled()) {
            Toast.makeText(this, R.string.view_requires_png, Toast.LENGTH_LONG).show();
            return;
        }
        startActivity(new Intent(this, activityClass));
    }

    public void onClear() {
        slate1.clear();
        slate2.clear();
    }

    public void onSave() {
        if (saveInProgress) {
            return;
        }
        saveInProgress = true;
        Toast.makeText(this, R.string.save_recognizing, Toast.LENGTH_SHORT).show();
        String lang = userPreferences.getRecognitionLanguageTag();
        recognitionService.ensureModel(lang, (ready, error) -> runOnUiThread(() -> {
            if (!ready) {
                saveInProgress = false;
                Toast.makeText(this, R.string.recognition_model_not_ready, Toast.LENGTH_LONG).show();
                return;
            }
            processSlate(slate1, 1, () -> processSlate(slate2, 2, this::finishSave));
        }));
    }

    private void processSlate(DrawingSlateView slate, int slateNum, Runnable next) {
        if (!slate.hasInk()) {
            Toast.makeText(this,
                    slateNum == 1 ? R.string.save_prompt_slate_1 : R.string.save_prompt_slate_2,
                    Toast.LENGTH_SHORT).show();
            next.run();
            return;
        }
        Ink ink = slate.buildInk();
        recognitionService.recognize(ink, new InkRecognitionService.RecognitionCallback() {
            @Override
            public void onSuccess(List<String> candidates) {
                runOnUiThread(() -> handleRecognitionResult(slate, slateNum, candidates, next));
            }

            @Override
            public void onFailure(Exception error) {
                runOnUiThread(() -> {
                    Log.e(Constants.LOG_TAG, "Recognition failed", error);
                    Toast.makeText(CaptureSriRama.this, R.string.recognition_failed, Toast.LENGTH_LONG).show();
                    next.run();
                });
            }
        });
    }

    private void handleRecognitionResult(DrawingSlateView slate, int slateNum,
                                         List<String> candidates, Runnable next) {
        NaamMatcher.MatchResult match = naamMatcher.match(candidates, userPreferences.getTargetPhraseId());
        if (match.matched) {
            counterStore.add(1);
            if (userPreferences.isSavePngEnabled()) {
                if (!slate.saveToStorage()) {
                    Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
                }
            }
            String msg = getString(R.string.counted_match, match.displayEn, match.recognizedText);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        } else {
            String shown = candidates.isEmpty() ? "?" : candidates.get(0);
            Toast.makeText(this, getString(R.string.no_match, shown), Toast.LENGTH_LONG).show();
        }
        next.run();
    }

    private void finishSave() {
        setCountText();
        onClear();
        saveInProgress = false;
    }

    @Override
    protected void onStart() {
        super.onStart();
        setCountText();
        Log.i(Constants.LOG_TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        invalidateOptionsMenu();
    }

    private void setCountText() {
        TextView countView = findViewById(R.id.countView);
        if (countView != null) {
            countView.setText(counterStore.getDisplayText());
            countView.setTextColor(Color.WHITE);
            countView.setTextSize(15f);
        }
    }
}