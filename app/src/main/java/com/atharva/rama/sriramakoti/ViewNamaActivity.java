package com.atharva.rama.sriramakoti;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

public class ViewNamaActivity extends AppCompatActivity {

    private GridView gridView;
    private SriramaViewAdapter adapter;
    private SriramaUtility sriramaUtility;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_nama);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        sriramaUtility = SriramaUtility.getInstance(getApplicationContext());
        Log.i(Constants.LOG_TAG, "ViewNamaActivity >> onCreate");

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(true);
        }
        adapter = new SriramaViewAdapter(getApplicationContext());
        prepareGridView();
    }

    private void prepareGridView() {
        gridView = findViewById(R.id.viewNamaGridView);
        gridView.setAdapter(adapter);
        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String message = getString(R.string.SriRama) + " " + position;
                Toast.makeText(getBaseContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        sriramaUtility.ensureStorageReady();
        adapter.setFileStrings(sriramaUtility.getFilesList());
        Log.i(Constants.LOG_TAG, "ViewNamaActivity >> onResume preparing view");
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