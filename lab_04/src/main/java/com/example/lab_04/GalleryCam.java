package com.example.lab_04;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GalleryCam extends AppCompatActivity {

    private RecyclerView recyclerGallery;
    private TextView tvEmptyGallery;
    private Button btnGalleryBack;

    private PhotoAdapter photoAdapter;

    private final List<Uri> photoList = new ArrayList<>();

    private final ActivityResultLauncher<String> requestPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            loadPhotos();
                        } else {
                            tvEmptyGallery.setText(
                                    "Storage permission is required to view photos."
                            );
                            tvEmptyGallery.setVisibility(View.VISIBLE);
                        }
                    }
            );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gallery_cam);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerGallery = findViewById(R.id.recyclerGallery);
        tvEmptyGallery = findViewById(R.id.tvEmptyGallery);
        btnGalleryBack = findViewById(R.id.btnGalleryBack);

        // Configure the photo grid
        recyclerGallery.setLayoutManager(
                new GridLayoutManager(this, 3)
        );

        // Back button
        btnGalleryBack.setOnClickListener(v -> finish());

        // Check storage permission on older Android versions
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED) {

            requestPermission.launch(
                    Manifest.permission.READ_EXTERNAL_STORAGE
            );

        } else {
            loadPhotos();
        }
    }

    private void loadPhotos() {

        photoList.clear();

        Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        String[] projection = {
                MediaStore.Images.Media._ID
        };

        String sortOrder =
                MediaStore.Images.Media.DATE_ADDED + " DESC";

        try (Cursor cursor = getContentResolver().query(
                collection,
                projection,
                null,
                null,
                sortOrder
        )) {

            if (cursor != null) {

                int idColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Images.Media._ID
                );

                while (cursor.moveToNext()) {

                    long id = cursor.getLong(idColumn);

                    Uri photoUri = Uri.withAppendedPath(
                            collection,
                            String.valueOf(id)
                    );

                    photoList.add(photoUri);
                }
            }

        } catch (SecurityException e) {
            tvEmptyGallery.setText("Unable to access photos.");
            tvEmptyGallery.setVisibility(View.VISIBLE);
            return;
        }

        // Update the gallery
        photoAdapter = new PhotoAdapter(
                this,
                photoList,
                photoUri -> {

                    Intent intent = new Intent(
                            GalleryCam.this,
                            PhotoViewer.class
                    );

                    intent.putExtra(
                            "photo_uri",
                            photoUri.toString()
                    );

                    startActivity(intent);
                }
        );

        recyclerGallery.setAdapter(photoAdapter);

        // Show empty message if there are no photos
        if (photoList.isEmpty()) {

            tvEmptyGallery.setVisibility(View.VISIBLE);
            recyclerGallery.setVisibility(View.GONE);

        } else {

            tvEmptyGallery.setVisibility(View.GONE);
            recyclerGallery.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (recyclerGallery != null) {
            loadPhotos();
        }
    }
}