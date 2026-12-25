package com.example.lab_04;

import android.content.Context;
import android.graphics.Bitmap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class DrawingManager {

    public static File saveDrawing(
            Context context,
            Bitmap bitmap) throws IOException {

        File directory = new File(
                context.getFilesDir(),
                "drawings"
        );

        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Could not create drawings directory");
        }

        File file = new File(
                directory,
                "drawing_" + System.currentTimeMillis() + ".png"
        );

        try (FileOutputStream output =
                     new FileOutputStream(file)) {

            if (!bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    output)) {

                throw new IOException("PNG compression failed");
            }
        }

        return file;
    }
}
