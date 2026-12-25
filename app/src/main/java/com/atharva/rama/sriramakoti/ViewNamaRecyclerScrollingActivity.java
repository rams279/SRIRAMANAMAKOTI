package com.atharva.rama.sriramakoti;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

public class ViewNamaRecyclerScrollingActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SriramaRecyclerViewAdapter adapter;
    private SriramaUtility sriramaUtility;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_nama_recycler);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        Log.i(Constants.LOG_TAG, "ViewNamaRecyclerScrollingActivity >> onCreate");

        sriramaUtility = SriramaUtility.getInstance(getApplicationContext());

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(true);
        }

        recyclerView = findViewById(R.id.viewNamaRecyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setItemViewCacheSize(16);
        recyclerView.setLayoutManager(new StaggeredGridLayoutManager(7, StaggeredGridLayoutManager.VERTICAL));

        adapter = new SriramaRecyclerViewAdapter(this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sriramaUtility.ensureStorageReady();
        if (adapter != null) {
            adapter.updateFiles(sriramaUtility.getFilesList());
        }
    }

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    MenuInflater inflater = getMenuInflater();
    inflater.inflate(R.menu.activity_nama_view_action_menu, menu);
    return super.onCreateOptionsMenu(menu);
  }

  @Override
  public boolean onOptionsItemSelected(@NonNull MenuItem item) {
    if (item.getItemId() == R.id.view_srirama_action_menu_print) {
      NamaPrintHelper.offerPrint(this);
      return true;
    }
    return super.onOptionsItemSelected(item);
  }
}