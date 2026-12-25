package com.atharva.rama.sriramakoti.welcome;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.capture.CaptureActivity;
import com.atharva.rama.sriramakoti.prefs.AppSettings;
import com.atharva.rama.sriramakoti.setup.SetupActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sri_rama_jayam_welcome);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        findViewById(R.id.welcomeView).setOnClickListener(v -> openNextScreen());
    }

    private void openNextScreen() {
        boolean ready = AppSettings.getInstance(this).isSetupComplete();
        startActivity(new Intent(this, ready ? CaptureActivity.class : SetupActivity.class));
    }
}
