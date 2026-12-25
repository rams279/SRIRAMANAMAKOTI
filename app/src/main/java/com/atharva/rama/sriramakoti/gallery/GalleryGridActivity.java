package com.atharva.rama.sriramakoti.gallery;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.GridView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.common.ScreenInsets;
import com.atharva.rama.sriramakoti.print.PrintCoordinator;
import com.atharva.rama.sriramakoti.storage.PngStore;

public class GalleryGridActivity extends AppCompatActivity {

    private GalleryGridAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_nama);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        ScreenInsets.applyTo(findViewById(R.id.galleryGridRoot));

        adapter = new GalleryGridAdapter(getApplicationContext());
        GridView gridView = findViewById(R.id.viewNamaGridView);
        gridView.setAdapter(adapter);
        gridView.setOnItemClickListener((parent, view, position, id) -> Toast.makeText(
                this, getString(R.string.SriRama) + " " + position, Toast.LENGTH_LONG).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        PngStore.getInstance(this).listFiles(adapter::setFiles);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.activity_nama_view_action_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.view_srirama_action_menu_print) {
            PrintCoordinator.offerPrint(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
