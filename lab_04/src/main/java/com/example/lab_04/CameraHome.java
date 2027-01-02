package com.example.lab_04;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CameraHome extends AppCompatActivity {


    private Button btnOpenCamera;
    private Button btnOpenGallery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_camera_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Connect XML buttons
        btnOpenCamera = findViewById(R.id.btnOpenCamera);
        btnOpenGallery = findViewById(R.id.btnOpenGallery);

        // Open camera activity
        btnOpenCamera.setOnClickListener(v -> {
            Intent intent = new Intent(
                    CameraHome.this,
                    Camera.class
            );
            startActivity(intent);
        });

        // Open gallery activity
        btnOpenGallery.setOnClickListener(v -> {
            Intent intent = new Intent(
                    CameraHome.this,
                    GalleryCam.class
            );
            startActivity(intent);
        });

        Button btnOpnGalVid = findViewById(R.id.btnGalVid);
        btnOpnGalVid.setOnClickListener(v->{
            Intent intent = new Intent(CameraHome.this,VideoGallery.class);
            startActivity(intent);
        });
    }
}
