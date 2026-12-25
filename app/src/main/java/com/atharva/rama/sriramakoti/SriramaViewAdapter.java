package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;

import java.io.File;

import static com.atharva.rama.sriramakoti.Constants.IMAGE_PADDING;

public class SriramaViewAdapter extends BaseAdapter {

    private final Context context;
    private final SriramaUtility sriramaUtility;
    private final String dataDirectory;
    private String[] fileNames = new String[0];

    public SriramaViewAdapter(Context context) {
        this.context = context;
        sriramaUtility = SriramaUtility.getInstance(context);
        dataDirectory = sriramaUtility.getDataDirectory();
        setFileStrings(sriramaUtility.getFilesList());
    }

    @Override
    public int getCount() {
        return fileNames.length;
    }

    @Override
    public Object getItem(int position) {
        return position < fileNames.length ? fileNames[position] : null;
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
            NamaThumbnailLoader.cancelPending(imageView);
        } else {
            imageView = new ImageView(context);
            int width = context.getResources().getDimensionPixelSize(R.dimen.image_w);
            int height = context.getResources().getDimensionPixelSize(R.dimen.image_h);
            imageView.setLayoutParams(new GridView.LayoutParams(width, height));
            imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            imageView.setPadding(IMAGE_PADDING, IMAGE_PADDING, IMAGE_PADDING, IMAGE_PADDING);
        }
        if (position < fileNames.length) {
            File file = new File(dataDirectory, fileNames[position]);
            NamaThumbnailLoader.load(imageView, file);
        } else {
            NamaThumbnailLoader.clearView(imageView);
        }
        return imageView;
    }

    public void setFileStrings(String[] names) {
        fileNames = names == null ? new String[0] : names;
        notifyDataSetChanged();
    }
}