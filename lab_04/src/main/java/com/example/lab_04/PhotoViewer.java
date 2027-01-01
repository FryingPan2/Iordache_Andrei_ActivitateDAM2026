package com.example.lab_04;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PhotoViewer extends AppCompatActivity {

    private ZoomableImageView zoomableImage;
    private Button btnViewerBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_photo_viewer);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Connect XML elements
        zoomableImage = findViewById(R.id.zoomableImage);
        btnViewerBack = findViewById(R.id.btnViewerBack);

        // Back button
        btnViewerBack.setOnClickListener(v -> finish());

        // Get selected photo URI
        String photoUriString = getIntent().getStringExtra("photo_uri");

        if (photoUriString != null) {

            Uri photoUri = Uri.parse(photoUriString);

            try {

                zoomableImage.setImageURI(photoUri);

                if (zoomableImage.getDrawable() == null) {
                    showError();
                }

            } catch (Exception e) {
                showError();
            }

        } else {
            showError();
        }
    }

    private void showError() {
        Toast.makeText(
                this,
                "Unable to open this photo.",
                Toast.LENGTH_LONG
        ).show();

        finish();
    }
}