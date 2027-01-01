package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** صورة المعلم: اختيار من الجهاز، قص مربع، وحفظ محلي يفضل بعد إغلاق التطبيق */
public class Photo {
    private static final String NAME = "teacher_photo.jpg";
    private static final int SAVE_SIZE = 512;

    public static File file(Context c) {
        return new File(c.getFilesDir(), NAME);
    }

    public static boolean exists(Context c) {
        try { return file(c).exists() && file(c).length() > 0; } catch (Exception e) { return false; }
    }

    public static void clear(Context c) {
        try { file(c).delete(); } catch (Exception e) { }
    }

    /** يحفظ الصورة المختارة مقصوصة مربعة */
    public static boolean save(Context c, Uri uri) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = c.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, o);
            if (in != null) in.close();
            if (o.outWidth <= 0 || o.outHeight <= 0) return false;

            int sample = 1;
            int small = Math.min(o.outWidth, o.outHeight);
            while (small / sample > SAVE_SIZE * 2) sample *= 2;

            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            in = c.getContentResolver().openInputStream(uri);
            Bitmap src = BitmapFactory.decodeStream(in, null, o2);
            if (in != null) in.close();
            if (src == null) return false;

            int side = Math.min(src.getWidth(), src.getHeight());
            int x = (src.getWidth() - side) / 2;
            int y = (src.getHeight() - side) / 2;
            Bitmap square = Bitmap.createBitmap(src, x, y, side, side);
            Bitmap toSave = square;
            if (side > SAVE_SIZE) toSave = Bitmap.createScaledBitmap(square, SAVE_SIZE, SAVE_SIZE, true);

            FileOutputStream out = new FileOutputStream(file(c));
            boolean ok = toSave.compress(Bitmap.CompressFormat.JPEG, 88, out);
            out.flush();
            out.close();
            return ok;
        } catch (Exception e) {
            return false;
        } catch (OutOfMemoryError e) {
            return false;
        }
    }

    /** يحمّل الصورة المحفوظة على شكل دايرة */
    public static Bitmap loadCircle(Context c, int sizePx) {
        try {
            if (!exists(c)) return null;
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 1;
            Bitmap b = BitmapFactory.decodeFile(file(c).getAbsolutePath(), o);
            if (b == null) return null;
            return circle(b, sizePx);
        } catch (Exception e) {
            return null;
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    public static Bitmap circle(Bitmap src, int sizePx) {
        int size = sizePx > 0 ? sizePx : Math.min(src.getWidth(), src.getHeight());
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Rect srcRect = new Rect(0, 0, src.getWidth(), src.getHeight());
        RectF dst = new RectF(0, 0, size, size);
        canvas.drawARGB(0, 0, 0, 0);
        canvas.drawOval(dst, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(src, srcRect, dst, paint);
        return out;
    }
}
