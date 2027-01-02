package com.example.lab_04;

import android.content.ContentUris;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import android.util.Size;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoHolder> {

    private final Context context;
    private final List<Uri> videos;
    private final OnVideoClickListener listener;

    public interface OnVideoClickListener {
        void onVideoClick(Uri uri);
    }

    public VideoAdapter(Context context, List<Uri> videos,
                        OnVideoClickListener listener) {
        this.context = context;
        this.videos = videos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VideoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_video, parent, false);
        return new VideoHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoHolder holder, int position) {
        Uri uri = videos.get(position);

        try {
            Bitmap thumbnail;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                thumbnail = context.getContentResolver()
                        .loadThumbnail(uri, new Size(300, 300), null);
            } else {
                long id = ContentUris.parseId(uri);
                thumbnail = android.provider.MediaStore.Video.Thumbnails
                        .getThumbnail(
                                context.getContentResolver(),
                                id,
                                android.provider.MediaStore.Video.Thumbnails.MINI_KIND,
                                null);
            }

            holder.thumbnail.setImageBitmap(thumbnail);

        } catch (IOException | RuntimeException e) {
            holder.thumbnail.setImageResource(
                    android.R.drawable.ic_media_play);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onVideoClick(uri);
            }
        });
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    static class VideoHolder extends RecyclerView.ViewHolder {

        ImageView thumbnail;

        VideoHolder(@NonNull View itemView) {
            super(itemView);
            thumbnail = itemView.findViewById(R.id.imgVideoThumbnail);
        }
    }
}