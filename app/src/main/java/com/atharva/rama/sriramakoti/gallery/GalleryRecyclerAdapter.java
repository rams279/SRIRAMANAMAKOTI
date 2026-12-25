package com.atharva.rama.sriramakoti.gallery;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.storage.PngStore;

import java.util.Arrays;

public class GalleryRecyclerAdapter extends RecyclerView.Adapter<GalleryRecyclerAdapter.ViewHolder> {

    private final PngStore pngStore;
    private final int columns;
    private String[] fileNames = new String[0];

    public GalleryRecyclerAdapter(Context context, int columns) {
        pngStore = PngStore.getInstance(context);
        this.columns = columns;
    }

    public void setFiles(String[] names) {
        if (!Arrays.equals(fileNames, names)) {
            fileNames = names;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.newsriramalist, parent, false);
        // Saved images are twice as wide as high, so the cells are too.
        view.getLayoutParams().height = Math.max(1, parent.getMeasuredWidth() / columns / 2);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ThumbnailLoader.load(holder.imageView, pngStore.resolveFile(fileNames[position]));
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        super.onViewRecycled(holder);
        ThumbnailLoader.clearView(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return fileNames.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imageView;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.recyclerImageView);
        }
    }
}
