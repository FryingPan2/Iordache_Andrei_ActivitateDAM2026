package com.example.lab_04;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.video.MediaStoreOutputOptions;
import androidx.camera.video.PendingRecording;
import androidx.camera.video.Quality;
import androidx.camera.video.QualitySelector;
import androidx.camera.video.Recorder;
import androidx.camera.video.Recording;
import androidx.camera.video.VideoCapture;
import androidx.camera.video.VideoRecordEvent;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executor;

public class CameraVideo extends AppCompatActivity {

    private PreviewView videoPreview;
    private Button btnRecordVideo;
    private Button btnVideoBack;
    private TextView tvRecordingTime;

    private VideoCapture<Recorder> videoCapture;
    private Recording recording;

    private boolean isRecording = false;
    private long recordingStartTime = 0;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isRecording) {
                long seconds = (System.currentTimeMillis()
                        - recordingStartTime) / 1000;

                long minutes = seconds / 60;
                long remainingSeconds = seconds % 60;

                tvRecordingTime.setText(
                        String.format(Locale.getDefault(),
                                "%02d:%02d", minutes, remainingSeconds));

                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    private final ActivityResultLauncher<String> cameraPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            startCamera();
                        } else {
                            Toast.makeText(this,
                                    "Camera permission is required",
                                    Toast.LENGTH_LONG).show();
                            finish();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_camera_video);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        videoPreview = findViewById(R.id.videoPreview);
        btnRecordVideo = findViewById(R.id.btnRecordVideo);
        btnVideoBack = findViewById(R.id.btnVideoBack);
        tvRecordingTime = findViewById(R.id.tvRecordingTime);

        btnVideoBack.setOnClickListener(v -> finish());

        btnRecordVideo.setOnClickListener(v -> {
            if (isRecording) {
                stopRecording();
            } else {
                startRecording();
            }
        });

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider =
                        cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();

                preview.setSurfaceProvider(
                        videoPreview.getSurfaceProvider());

                Recorder recorder = new Recorder.Builder()
                        .setQualitySelector(
                                QualitySelector.from(Quality.HD))
                        .build();

                videoCapture = VideoCapture.withOutput(recorder);

                cameraProvider.unbindAll();

                cameraProvider.bindToLifecycle(
                        this,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        videoCapture
                );

            } catch (Exception e) {
                Toast.makeText(this,
                        "Could not start camera: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }

        }, ContextCompat.getMainExecutor(this));
    }

    private void startRecording() {

        if (videoCapture == null) {
            Toast.makeText(this, "Camera is not ready",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = "VID_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss",
                        Locale.getDefault()).format(new Date()) + ".mp4";

        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");

        contentValues.put(MediaStore.Video.Media.RELATIVE_PATH,
                "Movies/MyCamera");

        MediaStoreOutputOptions outputOptions =
                new MediaStoreOutputOptions.Builder(
                        getContentResolver(),
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
                        .setContentValues(contentValues)
                        .build();

        PendingRecording pendingRecording =
                videoCapture.getOutput()
                        .prepareRecording(this, outputOptions);

        Executor executor = ContextCompat.getMainExecutor(this);

        recording = pendingRecording.start(executor, event -> {

            if (event instanceof VideoRecordEvent.Start) {

                isRecording = true;
                recordingStartTime = System.currentTimeMillis();

                btnRecordVideo.setText("STOP");
                btnRecordVideo.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.DKGRAY));

                timerHandler.post(timerRunnable);

            } else if (event instanceof VideoRecordEvent.Finalize) {

                isRecording = false;
                timerHandler.removeCallbacks(timerRunnable);

                VideoRecordEvent.Finalize finalizeEvent =
                        (VideoRecordEvent.Finalize) event;

                recording = null;
                btnRecordVideo.setText("REC");
                btnRecordVideo.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.RED));

                tvRecordingTime.setText("00:00");

                if (finalizeEvent.hasError()) {
                    Toast.makeText(this,
                            "Video recording failed: "
                                    + finalizeEvent.getError(),
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this,
                            "Video saved successfully!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void stopRecording() {
        if (recording != null) {
            recording.stop();
        }
    }

    @Override
    protected void onDestroy() {
        if (recording != null) {
            recording.stop();
            recording = null;
        }

        timerHandler.removeCallbacks(timerRunnable);
        super.onDestroy();
    }
}