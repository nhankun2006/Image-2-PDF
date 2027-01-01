package com.anonymous.imagetopdf.core;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

public class PdfProcessor {
    private static final String TAG = "PdfProcessor";

    public interface ProgressCallback {
        void onProgress(int current, int total);
    }

    public static File generatePdf(
        Context context,
        List<String> imageUris,
        List<Integer> rotations,
        String pageSize,
        String orientation,
        String quality,
        String compressionMode,
        ProgressCallback progressCallback
    ) throws Exception {
        Log.d(TAG, "generatePdf called with " + imageUris.size() + " images");

        File cacheDir = context.getCacheDir();
        File outFile = new File(cacheDir, "ImageToPDF_" + System.currentTimeMillis() + ".pdf");

        if ("Origin".equals(compressionMode)) {
            JpegToPdfWriter.generatePdf(context, imageUris, rotations, pageSize, orientation, outFile, progressCallback);
        } else {
            generatePdfNative(context, imageUris, rotations, pageSize, orientation, quality, outFile, progressCallback);
        }

        // Clean up old cached PDFs to prevent storage bloat
        File[] cachedFiles = cacheDir.listFiles();
        if (cachedFiles != null) {
            for (File file : cachedFiles) {
                if (file.getName().startsWith("ImageToPDF_")
                    && file.getName().endsWith(".pdf")
                    && !file.equals(outFile)) {
                    file.delete();
                }
            }
        }

        return outFile;
    }

    private static void generatePdfNative(
        Context context,
        List<String> imageUris,
        List<Integer> rotations,
        String pageSize,
        String orientation,
        String quality,
        File outFile,
        ProgressCallback progressCallback
    ) throws Exception {
        PdfDocument document = new PdfDocument();
        int total = imageUris.size();
        int current = 0;

        try {
            for (int i = 0; i < total; i++) {
                Uri uri = Uri.parse(imageUris.get(i));
                int rotation = (rotations != null && i < rotations.size()) ? normalizeRotation(rotations.get(i)) : 0;

                Bitmap bitmap = decodeBitmap(context, uri, quality);
                if (bitmap == null) {
                    current++;
                    if (progressCallback != null) {
                        progressCallback.onProgress(current, total);
                    }
                    continue;
                }

                if (rotation != 0) {
                    Matrix rotateMatrix = new Matrix();
                    rotateMatrix.postRotate(rotation);
                    Bitmap rotated = Bitmap.createBitmap(
                        bitmap,
                        0,
                        0,
                        bitmap.getWidth(),
                        bitmap.getHeight(),
                        rotateMatrix,
                        true
                    );
                    if (rotated != bitmap) {
                        bitmap.recycle();
                        bitmap = rotated;
                    }
                }

                int imgW = bitmap.getWidth();
                int imgH = bitmap.getHeight();

                int[] pageDimens = resolvePageDimensions(pageSize, orientation, imgW, imgH);
                int pageW = pageDimens[0];
                int pageH = pageDimens[1];

                PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageW, pageH, i + 1).create();
                PdfDocument.Page page = document.startPage(pageInfo);
                Canvas canvas = page.getCanvas();

                if ("FitImage".equals(pageSize)) {
                    canvas.drawBitmap(bitmap, 0, 0, null);
                } else {
                    float scale = Math.min((float) pageW / imgW, (float) pageH / imgH);
                    float drawW = imgW * scale;
                    float drawH = imgH * scale;
                    float x = (pageW - drawW) / 2f;
                    float y = (pageH - drawH) / 2f;

                    Matrix matrix = new Matrix();
                    matrix.postScale(scale, scale);
                    matrix.postTranslate(x, y);
                    canvas.drawBitmap(bitmap, matrix, null);
                }

                document.finishPage(page);
                bitmap.recycle();

                current++;
                if (progressCallback != null) {
                    progressCallback.onProgress(current, total);
                }
            }

            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                document.writeTo(fos);
            }
        } finally {
            document.close();
        }
    }

    private static Bitmap decodeBitmap(Context context, Uri uri, String quality) throws Exception {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            if (is == null) return null;
            BitmapFactory.decodeStream(is, null, options);
        }

        int maxDim;
        switch (quality) {
            case "Low":
                maxDim = 800;
                break;
            case "Medium":
                maxDim = 1500;
                break;
            case "High":
            default:
                maxDim = 2500;
                break;
        }

        int inSampleSize = 1;
        if (options.outHeight > maxDim || options.outWidth > maxDim) {
            int halfH = options.outHeight / 2;
            int halfW = options.outWidth / 2;
            while ((halfH / inSampleSize) >= maxDim && (halfW / inSampleSize) >= maxDim) {
                inSampleSize *= 2;
            }
        }

        options.inJustDecodeBounds = false;
        options.inSampleSize = inSampleSize;
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            if (is == null) return null;
            return BitmapFactory.decodeStream(is, null, options);
        }
    }

    static int normalizeRotation(int degrees) {
        int normalized = degrees % 360;
        if (normalized < 0) normalized += 360;
        return normalized;
    }

    private static int[] resolvePageDimensions(String pageSize, String orientation, int imgW, int imgH) {
        if ("FitImage".equals(pageSize)) {
            return new int[]{imgW, imgH};
        }

        int baseW;
        int baseH;
        if ("Letter".equals(pageSize)) {
            baseW = 612;
            baseH = 792;
        } else {
            baseW = 595;
            baseH = 842;
        }

        boolean isLandscape = "Landscape".equals(orientation);
        int pageW = isLandscape ? baseH : baseW;
        int pageH = isLandscape ? baseW : baseH;

        return new int[]{pageW, pageH};
    }
}
