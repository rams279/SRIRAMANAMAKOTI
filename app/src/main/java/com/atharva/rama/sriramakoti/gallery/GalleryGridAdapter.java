package com.atharva.rama.sriramakoti.gallery;

import static com.atharva.rama.sriramakoti.common.AppConstants.IMAGE_PADDING;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;

import com.atharva.rama.sriramakoti.storage.PngStore;

import java.util.Arrays;

public class GalleryGridAdapter extends BaseAdapter {

    private final Context context;
    private final PngStore pngStore;
    private String[] fileNames = new String[0];

    public GalleryGridAdapter(Context context) {
        this.context = context;
        pngStore = PngStore.getInstance(context);
    }

    @Override
    public int getCount() {
        return fileNames.length;
    }

    @Override
    public Object getItem(int position) {
        return fileNames[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView imageView;
        if (convertView instanceof ImageView) {
            imageView = (ImageView) convertView;
        } else {
            imageView = new ImageView(context);
            // Saved images are twice as wide as they are high.
            int height = ((GridView) parent).getColumnWidth() / 2;
            imageView.setLayoutParams(new GridView.LayoutParams(GridView.LayoutParams.MATCH_PARENT, height));
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.setPadding(IMAGE_PADDING, IMAGE_PADDING, IMAGE_PADDING, IMAGE_PADDING);
        }
        ThumbnailLoader.load(imageView, pngStore.resolveFile(fileNames[position]));
        return imageView;
    }

    public void setFiles(String[] names) {
        if (!Arrays.equals(fileNames, names)) {
            fileNames = names;
            notifyDataSetChanged();
        }
    }
}
