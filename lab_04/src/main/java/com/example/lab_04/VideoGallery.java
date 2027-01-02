package com.example.lab_04;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class VideoGallery extends AppCompatActivity {

    private RecyclerView recyclerVideos;
    private TextView tvEmptyVideos;
    private final List<Uri> videoList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_video_gallery);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerVideos = findViewById(R.id.recyclerVideos);
        tvEmptyVideos = findViewById(R.id.tvEmptyVideos);

        Button back = findViewById(R.id.btnVideoGalleryBack);
        back.setOnClickListener(v -> finish());

        recyclerVideos.setLayoutManager(new GridLayoutManager(this, 3));

        loadVideos();
    }

    private void loadVideos() {

        videoList.clear();

        String[] projection = {
                MediaStore.Video.Media._ID
        };

        String selection = null;
        String[] selectionArgs = null;

        if (android.os.Build.VERSION.SDK_INT >=
                android.os.Build.VERSION_CODES.Q) {
            selection = MediaStore.Video.Media.RELATIVE_PATH + "=?";
            selectionArgs = new String[]{"Movies/MyCamera/"};
        }

        String sortOrder =
                MediaStore.Video.Media.DATE_ADDED + " DESC";

        try (Cursor cursor = getContentResolver().query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder)) {

            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(
                        MediaStore.Video.Media._ID);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);

                    Uri uri = Uri.withAppendedPath(
                            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                            String.valueOf(id));

                    videoList.add(uri);
                }
            }

        } catch (Exception e) {
            tvEmptyVideos.setText("Could not load videos.");
            tvEmptyVideos.setVisibility(TextView.VISIBLE);
            return;
        }

        if (videoList.isEmpty()) {
            tvEmptyVideos.setText("No videos recorded yet.");
            tvEmptyVideos.setVisibility(TextView.VISIBLE);
        } else {
            tvEmptyVideos.setVisibility(TextView.GONE);
        }

        VideoAdapter adapter = new VideoAdapter(
                this,
                videoList,
                uri -> {
                    Intent intent = new Intent(
                            VideoGallery.this,
                            VideoPlayer2.class);

                    intent.putExtra("video_uri", uri.toString());
                    startActivity(intent);
                }
        );

        recyclerVideos.setAdapter(adapter);
    }
}