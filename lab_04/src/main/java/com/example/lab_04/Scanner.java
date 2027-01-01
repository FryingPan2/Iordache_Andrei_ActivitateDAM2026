package com.example.lab_04;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class Scanner extends AppCompatActivity {

    private PreviewView previewView;
    private Button btnScan;
    private TextView tvResult;

    private ProcessCameraProvider cameraProvider;
    private BarcodeScanner barcodeScanner;

    private ExecutorService cameraExecutor;

    private boolean scannerActive = false;
    private final AtomicBoolean scanCompleted = new AtomicBoolean(false);

    @ExperimentalGetImage
    private final ActivityResultLauncher<String> requestPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            startScanner();
                        } else {
                            tvResult.setText("Camera permission is required.");
                        }
                    }
            );


    @ExperimentalGetImage
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scanner);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // Connect XML elements to Java
        previewView = findViewById(R.id.previewView);
        btnScan = findViewById(R.id.btnScan);
        tvResult = findViewById(R.id.tvResult);

        // Create camera executor
        cameraExecutor = Executors.newSingleThreadExecutor();

        // Initialize ML Kit
        barcodeScanner = BarcodeScanning.getClient();

        // Scanner button
        btnScan.setOnClickListener(v -> {

            if (scannerActive) {
                stopScanner();
                tvResult.setText("Scanner stopped.");
            } else {

                scanCompleted.set(false);

                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED) {

                    startScanner();

                } else {
                    requestPermission.launch(Manifest.permission.CAMERA);
                }
            }
        });
    }

@ExperimentalGetImage
    private void startScanner() {

        scannerActive = true;

        previewView.setVisibility(View.VISIBLE);
        btnScan.setText("STOP SCANNER");
        tvResult.setText("Point your camera at a QR code...");

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {

            try {

                cameraProvider = cameraProviderFuture.get();

                // Camera preview
                Preview preview = new Preview.Builder().build();

                preview.setSurfaceProvider(
                        previewView.getSurfaceProvider()
                );

                // Image analysis
                ImageAnalysis imageAnalysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                                )
                                .build();

                imageAnalysis.setAnalyzer(
                        cameraExecutor,
                        imageProxy -> processImage(imageProxy)
                );

                // Use the back camera
                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;

                // Connect camera to the activity
                cameraProvider.unbindAll();

                cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageAnalysis
                );

            } catch (Exception e) {
                scannerActive = false;
                tvResult.setText("Camera error: " + e.getMessage());
                previewView.setVisibility(View.GONE);
                btnScan.setText("ACTIVATE SCANNER");
            }

        }, ContextCompat.getMainExecutor(this));
    }

    @ExperimentalGetImage
    private void processImage(ImageProxy imageProxy) {

        if (!scannerActive || scanCompleted.get()) {
            imageProxy.close();
            return;
        }

        android.media.Image mediaImage = imageProxy.getImage();

        if (mediaImage == null) {
            imageProxy.close();
            return;
        }

        InputImage image = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.getImageInfo().getRotationDegrees()
        );

        barcodeScanner.process(image)
                .addOnSuccessListener(barcodes -> {

                    if (!scannerActive || scanCompleted.get()) {
                        return;
                    }

                    for (Barcode barcode : barcodes) {

                        String result = barcode.getRawValue();

                        if (result != null &&
                                scanCompleted.compareAndSet(false, true)) {

                            runOnUiThread(() -> {

                                tvResult.setText(
                                        "Scanned result:\n\n" + result
                                );

                                stopScanner();

                            });

                            break;
                        }
                    }

                })
                .addOnFailureListener(e -> {
                    // Ignore individual frame scanning errors
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void stopScanner() {

        scannerActive = false;

        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }

        previewView.setVisibility(View.GONE);
        btnScan.setText("ACTIVATE SCANNER");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        scannerActive = false;

        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }

        if (barcodeScanner != null) {
            barcodeScanner.close();
        }

        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
    }
}