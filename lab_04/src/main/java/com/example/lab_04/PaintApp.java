package com.example.lab_04;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;

public class PaintApp extends AppCompatActivity {
    private DrawingView drawingView;

    private boolean hasSaved = false;
    private boolean modified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_paint_app);

        drawingView = findViewById(R.id.drawingView);

        Button pencil = findViewById(R.id.btnPencil);
        Button eraser = findViewById(R.id.btnEraser);
        Button color = findViewById(R.id.btnColor);
        Button undo = findViewById(R.id.btnUndo);
        Button save = findViewById(R.id.btnSave);

        SeekBar pencilSize = findViewById(R.id.seekPencil);
        SeekBar eraserSize = findViewById(R.id.seekEraser);

        pencil.setOnClickListener(v -> {
            drawingView.setEraser(false);
        });

        eraser.setOnClickListener(v -> {
            drawingView.setEraser(true);
        });

        Button btnGal = findViewById(R.id.btndrwGal);

        btnGal.setOnClickListener(v->{
            Intent it = new Intent(PaintApp.this,GalleryActivity.class);
            startActivity(it);
        });
        color.setOnClickListener(v -> {

            int[] colors = {
                    Color.BLACK,
                    Color.RED,
                    Color.BLUE,
                    Color.GREEN,
                    Color.YELLOW,
                    Color.MAGENTA,
                    Color.CYAN
            };

            String[] names = {
                    "Black", "Red", "Blue",
                    "Green", "Yellow",
                    "Magenta", "Cyan"
            };

            new AlertDialog.Builder(this)
                    .setTitle("Choose a color")
                    .setItems(names, (dialog, which) -> {

                        drawingView.setColor(colors[which]);
                    })
                    .show();
        });

        undo.setOnClickListener(v -> {
            drawingView.undo();
        });

        pencilSize.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        drawingView.setPencilSize(progress + 1);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        eraserSize.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        drawingView.setEraserSize(progress + 1);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        save.setOnClickListener(v -> saveDrawing());
    }

    private void saveDrawing() {

        if (drawingView.getBitmap() == null) {
            return;
        }

        if (hasSaved && !modified) {

            new AlertDialog.Builder(this)
                    .setTitle("Save again?")
                    .setMessage(
                            "You haven't modified this drawing " +
                                    "since the last save. Save another copy?"
                    )
                    .setPositiveButton("Save anyway",
                            (dialog, which) -> performSave())
                    .setNegativeButton("Cancel", null)
                    .show();

        } else {

            performSave();
        }
    }

    private void performSave() {

        try {

            File file = DrawingManager.saveDrawing(
                    this,
                    drawingView.getBitmap()
            );

            hasSaved = true;
            modified = false;

            Toast.makeText(
                    this,
                    "Saved: " + file.getName(),
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Error saving drawing: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}