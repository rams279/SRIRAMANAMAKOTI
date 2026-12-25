package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;

public class SriramaRecyclerViewAdapter extends RecyclerView.Adapter<SriramaRecyclerViewAdapter.ViewHolder> {

    private final String dataDirectory;
    private String[] fileNames = new String[0];

    public SriramaRecyclerViewAdapter(Context context) {
        dataDirectory = SriramaUtility.getInstance(context).getDataDirectory();
        updateFiles(SriramaUtility.getInstance(context).getFilesList());
    }

    public void updateFiles(String[] names) {
        fileNames = names == null ? new String[0] : names;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.newsriramalist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (position < 0 || position >= fileNames.length) {
            NamaThumbnailLoader.clearView(holder.imageView);
            return;
        }
        File imageFile = new File(dataDirectory, fileNames[position]);
        NamaThumbnailLoader.load(holder.imageView, imageFile);
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        super.onViewRecycled(holder);
        NamaThumbnailLoader.clearView(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return fileNames.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final AppCompatImageView imageView;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.recyclerImageView);
            int width = itemView.getResources().getDimensionPixelSize(R.dimen.image_w);
            int height = itemView.getResources().getDimensionPixelSize(R.dimen.image_h);
            imageView.setLayoutParams(new LinearLayout.LayoutParams(width, height));
            imageView.setMaxWidth(width);
            imageView.setMaxHeight(height);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        }
    }
}