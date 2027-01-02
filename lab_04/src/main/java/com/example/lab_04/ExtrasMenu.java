package com.example.lab_04;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ExtrasMenu extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_extras_menu);


        Button btnPaint = findViewById(R.id.btnPaint);

        btnPaint.setOnClickListener(v->{
            Intent it = new Intent(ExtrasMenu.this,PaintApp.class);
            startActivity(it);
        });

        Button btnAudio = findViewById(R.id.btnAudPl);

        btnAudio.setOnClickListener(v->{
            Intent it = new Intent(ExtrasMenu.this,AudioPlayer.class);
            startActivity(it);
        });

        Button btnVd = findViewById(R.id.btnVid);

        btnVd.setOnClickListener(v->{
            Intent it = new Intent(ExtrasMenu.this,VideoPlayer.class);
            startActivity(it);
        });

        Button btnScn = findViewById(R.id.btnScn);
        btnScn.setOnClickListener(v->{
            Intent it = new Intent(ExtrasMenu.this,Scanner.class);
            startActivity(it);
        });

        Button btnMp = findViewById(R.id.btnMp);

        btnMp.setOnClickListener(v->{
            Intent it = new Intent(ExtrasMenu.this,MapApp.class);

            startActivity(it);
        });

        Button btnCam = findViewById(R.id.btnCam);
        btnCam.setOnClickListener(v->{
            Intent it = new Intent(ExtrasMenu.this, CameraHome.class);
            startActivity(it);
        });

        Button btnVid = findViewById(R.id.btnFilm);
        btnVid.setOnClickListener(v->{
            Intent it = new Intent(ExtrasMenu.this,CameraVideo.class);
            startActivity(it);
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}