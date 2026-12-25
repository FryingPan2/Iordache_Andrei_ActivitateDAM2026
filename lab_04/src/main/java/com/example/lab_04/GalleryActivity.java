package com.example.lab_04;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.Gravity;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;
import androidx.activity.OnBackPressedCallback;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

public class GalleryActivity extends AppCompatActivity {

    private GridView galleryGrid;
    private FrameLayout rootLayout;

    private LinearLayout galleryLayout;
    private FrameLayout viewerLayout;

    private File[] imageFiles;

    private ZoomImageView zoomImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (viewerLayout != null) {

                            closeViewer();

                        } else {

                            setEnabled(false);

                            getOnBackPressedDispatcher()
                                    .onBackPressed();
                        }
                    }
                }
        );
        createGalleryLayout();
        loadImages();
    }

    // ------------------------------------------------
    // GALLERY INTERFACE
    // ------------------------------------------------

    private void createGalleryLayout() {

        rootLayout = new FrameLayout(this);

        galleryLayout = new LinearLayout(this);
        galleryLayout.setOrientation(LinearLayout.VERTICAL);
        galleryLayout.setBackgroundColor(0xFFEEEEEE);

        // Gallery title

        TextView title = new TextView(this);

        title.setText("My Drawings");
        title.setTextSize(24);
        title.setTextColor(0xFF000000);
        title.setPadding(20, 20, 20, 20);

        galleryLayout.addView(title);

        // Image grid

        galleryGrid = new GridView(this);

        galleryGrid.setNumColumns(3);
        galleryGrid.setVerticalSpacing(8);
        galleryGrid.setHorizontalSpacing(8);
        galleryGrid.setPadding(8, 8, 8, 8);
        galleryGrid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);

        galleryLayout.addView(
                galleryGrid,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        rootLayout.addView(galleryLayout);

        setContentView(rootLayout);
    }

    // ------------------------------------------------
    // LOAD SAVED IMAGES
    // ------------------------------------------------

    private void loadImages() {

        File directory = new File(
                getFilesDir(),
                "drawings"
        );

        if (!directory.exists()) {
            directory.mkdirs();
        }

        imageFiles = directory.listFiles(
                file -> file.isFile()
                        && file.getName().toLowerCase().endsWith(".png")
        );

        if (imageFiles == null) {
            imageFiles = new File[0];
        }

        // Newest images first

        Arrays.sort(
                imageFiles,
                Comparator.comparingLong(File::lastModified).reversed()
        );

        galleryGrid.setAdapter(new ImageAdapter());

        if (imageFiles.length == 0) {

            Toast.makeText(
                    this,
                    "No saved drawings yet.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // ------------------------------------------------
    // IMAGE GRID ADAPTER
    // ------------------------------------------------

    private class ImageAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return imageFiles.length;
        }

        @Override
        public Object getItem(int position) {
            return imageFiles[position];
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(
                int position,
                View convertView,
                android.view.ViewGroup parent) {

            ImageView imageView;

            if (convertView == null) {

                imageView = new ImageView(GalleryActivity.this);

                imageView.setLayoutParams(
                        new GridView.LayoutParams(
                                GridView.LayoutParams.MATCH_PARENT,
                                120
                        )
                );

                imageView.setScaleType(
                        ImageView.ScaleType.CENTER_CROP
                );

                imageView.setBackgroundColor(0xFFFFFFFF);

            } else {

                imageView = (ImageView) convertView;
            }

            File imageFile = imageFiles[position];

            // Load a small thumbnail instead of
            // loading the full image into memory.

            Bitmap thumbnail = decodeThumbnail(
                    imageFile,
                    300,
                    300
            );

            imageView.setImageBitmap(thumbnail);

            imageView.setOnClickListener(v -> {
                openImage(imageFile);
            });

            return imageView;
        }
    }

    // ------------------------------------------------
    // THUMBNAIL DECODING
    // ------------------------------------------------

    private Bitmap decodeThumbnail(
            File file,
            int reqWidth,
            int reqHeight) {

        BitmapFactory.Options options =
                new BitmapFactory.Options();

        options.inJustDecodeBounds = true;

        BitmapFactory.decodeFile(
                file.getAbsolutePath(),
                options
        );

        options.inSampleSize = calculateSampleSize(
                options,
                reqWidth,
                reqHeight
        );

        options.inJustDecodeBounds = false;

        return BitmapFactory.decodeFile(
                file.getAbsolutePath(),
                options
        );
    }

    private int calculateSampleSize(
            BitmapFactory.Options options,
            int reqWidth,
            int reqHeight) {

        int height = options.outHeight;
        int width = options.outWidth;

        int sampleSize = 1;

        while (height / sampleSize > reqHeight * 2
                || width / sampleSize > reqWidth * 2) {

            sampleSize *= 2;
        }

        return sampleSize;
    }

    // ------------------------------------------------
    // OPEN IMAGE VIEWER
    // ------------------------------------------------

    private void openImage(File imageFile) {

        Bitmap bitmap = BitmapFactory.decodeFile(
                imageFile.getAbsolutePath()
        );

        if (bitmap == null) {

            Toast.makeText(
                    this,
                    "Unable to open image.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        viewerLayout = new FrameLayout(this);

        viewerLayout.setBackgroundColor(0xFF202020);

        zoomImageView = new ZoomImageView(this);

        zoomImageView.setImageBitmap(bitmap);

        viewerLayout.addView(
                zoomImageView,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                )
        );

        // Back button

        Button backButton = new Button(this);

        backButton.setText("Back");

        FrameLayout.LayoutParams backParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.START
                );

        backParams.setMargins(12, 12, 0, 0);

        viewerLayout.addView(backButton, backParams);

        backButton.setOnClickListener(v -> closeViewer());

        // Hide gallery and display viewer

        galleryLayout.setVisibility(View.GONE);

        rootLayout.addView(viewerLayout);
    }

    // ------------------------------------------------
    // CLOSE VIEWER
    // ------------------------------------------------

    private void closeViewer() {

        if (viewerLayout != null) {

            rootLayout.removeView(viewerLayout);

            viewerLayout = null;
            zoomImageView = null;
        }

        galleryLayout.setVisibility(View.VISIBLE);
    }

    // ------------------------------------------------
    // ANDROID BACK BUTTON
    // ------------------------------------------------

    // Refresh gallery when returning to activity

    @Override
    protected void onResume() {

        super.onResume();

        if (galleryGrid != null) {
            loadImages();
        }
    }
}
