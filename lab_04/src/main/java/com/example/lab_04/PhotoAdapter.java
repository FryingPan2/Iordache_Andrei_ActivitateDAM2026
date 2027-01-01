package com.example.lab_04;

import android.content.ContentUris;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.List;

public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {

    private final Context context;
    private final List<Uri> photos;
    private final OnPhotoClickListener listener;

    public interface OnPhotoClickListener {
        void onPhotoClick(Uri photoUri);
    }

    public PhotoAdapter(
            Context context,
            List<Uri> photos,
            OnPhotoClickListener listener
    ) {
        this.context = context;
        this.photos = photos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_photo, parent, false);

        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PhotoViewHolder holder,
            int position
    ) {
        Uri photoUri = photos.get(position);

        try {
            Bitmap thumbnail;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                thumbnail = context.getContentResolver()
                        .loadThumbnail(
                                photoUri,
                                new android.util.Size(300, 300),
                                null
                        );
            } else {
                long id = ContentUris.parseId(photoUri);

                thumbnail = MediaStore.Images.Thumbnails.getThumbnail(
                        context.getContentResolver(),
                        id,
                        MediaStore.Images.Thumbnails.MINI_KIND,
                        null
                );
            }

            holder.imgPhoto.setImageBitmap(thumbnail);

        } catch (IOException | RuntimeException e) {
            holder.imgPhoto.setImageURI(photoUri);
        }

        holder.itemView.setOnClickListener(v ->
                listener.onPhotoClick(photoUri)
        );
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgPhoto;

        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgPhoto = itemView.findViewById(R.id.imgPhoto);
        }
    }
}
