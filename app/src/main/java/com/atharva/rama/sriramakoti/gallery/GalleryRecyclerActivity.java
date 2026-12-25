package com.atharva.rama.sriramakoti.gallery;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.common.ScreenInsets;
import com.atharva.rama.sriramakoti.print.PrintCoordinator;
import com.atharva.rama.sriramakoti.storage.PngStore;

public class GalleryRecyclerActivity extends AppCompatActivity {

    private static final int COLUMNS = 7;

    private GalleryRecyclerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_nama_recycler);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        ScreenInsets.applyTo(findViewById(R.id.galleryRecyclerRoot));

        adapter = new GalleryRecyclerAdapter(this, COLUMNS);
        RecyclerView recyclerView = findViewById(R.id.viewNamaRecyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setItemViewCacheSize(16);
        recyclerView.setLayoutManager(new GridLayoutManager(this, COLUMNS));
        recyclerView.setAdapter(adapter);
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
