package com.example.lab_04;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class Camera extends AppCompatActivity {

    private PreviewView cameraPreview;
    private Button btnTakePhoto;
    private Button btnBack;

    private ImageCapture imageCapture;
    private ProcessCameraProvider cameraProvider;

    private final ActivityResultLauncher<String> requestPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            startCamera();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Camera permission is required.",
                                    Toast.LENGTH_LONG
                            ).show();
                            finish();
                        }
                    }
            );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_camera);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cameraPreview = findViewById(R.id.cameraPreview);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnBack = findViewById(R.id.btnBack);

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Take photo button
        btnTakePhoto.setOnClickListener(v -> takePhoto());

        // Check camera permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED) {

            startCamera();

        } else {
            requestPermission.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {

            try {

                cameraProvider = cameraProviderFuture.get();

                // Create camera preview
                Preview preview = new Preview.Builder().build();

                preview.setSurfaceProvider(
                        cameraPreview.getSurfaceProvider()
                );

                // Configure photo capture
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(
                                ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                        )
                        .build();

                // Select rear camera
                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;

                // Remove previous camera bindings
                cameraProvider.unbindAll();

                // Connect camera to activity
                cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageCapture
                );

            } catch (ExecutionException | InterruptedException e) {

                Toast.makeText(
                        this,
                        "Unable to start camera: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Camera error: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }

        }, ContextCompat.getMainExecutor(this));
    }

    private void takePhoto() {

        if (imageCapture == null) {
            Toast.makeText(
                    this,
                    "Camera is not ready.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        btnTakePhoto.setEnabled(false);

        // Create a unique filename
        String filename = "IMG_" +
                new SimpleDateFormat(
                        "yyyyMMdd_HHmmss",
                        Locale.getDefault()
                ).format(new Date());

        // Photo information
        ContentValues contentValues = new ContentValues();

        contentValues.put(
                MediaStore.Images.Media.DISPLAY_NAME,
                filename
        );

        contentValues.put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/jpeg"
        );

        // Save photos in Pictures/MyCamera
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/MyCamera"
            );
        }

        // Configure photo output
        ImageCapture.OutputFileOptions outputOptions =
                new ImageCapture.OutputFileOptions.Builder(
                        getContentResolver(),
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                ).build();

        // Capture and save photo
        imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {

                    @Override
                    public void onImageSaved(
                            ImageCapture.OutputFileResults outputFileResults
                    ) {

                        Toast.makeText(
                                Camera.this,
                                "Photo saved successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        btnTakePhoto.setEnabled(true);
                    }

                    @Override
                    public void onError(ImageCaptureException exception) {

                        Toast.makeText(
                                Camera.this,
                                "Photo capture failed: " +
                                        exception.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        btnTakePhoto.setEnabled(true);
                    }
                }
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
    }
}