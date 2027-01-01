package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** كتاب PDF مدمج جوه التطبيق (assets) وبيترسم بالـPdfRenderer الرسمي — من غير نت ولا مكتبات برّا */
public class PdfBook {
    private final PdfRenderer renderer;
    private final ParcelFileDescriptor pfd;
    private final int pages;

    private PdfBook(File f) throws Exception {
        pfd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
        renderer = new PdfRenderer(pfd);
        pages = renderer.getPageCount();
    }

    /** ينسخ الـPDF من assets لأول مرة (الملف لازم يكون ملف حقيقي عشان PdfRenderer يقراه) */
    public static File local(Context c, String asset) {
        try {
            File dir = new File(c.getFilesDir(), "books");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, asset);
            long want = assetSize(c, "books/" + asset);
            if (out.exists()) {
                if (want > 0 && out.length() == want) return out;
                if (want <= 0 && out.length() > 100000) return out;
            }

            InputStream in = c.getAssets().open("books/" + asset);
            File tmp = new File(dir, asset + ".part");
            FileOutputStream fos = new FileOutputStream(tmp);
            byte[] buf = new byte[1 << 16];
            int n;
            long total = 0;
            while ((n = in.read(buf)) > 0) { fos.write(buf, 0, n); total += n; }
            fos.flush();
            fos.close();
            in.close();
            if (want > 0 && total != want) { tmp.delete(); return null; }
            if (out.exists()) out.delete();
            if (!tmp.renameTo(out)) { tmp.delete(); return null; }
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private static long assetSize(Context c, String path) {
        android.content.res.AssetFileDescriptor a = null;
        try {
            a = c.getAssets().openFd(path);
            return a.getLength();
        } catch (Exception e) {
            return -1;
        } finally {
            try { if (a != null) a.close(); } catch (Exception e) { }
        }
    }

    public static PdfBook open(Context c, String asset) {
        File f = local(c, asset);
        if (f == null) return null;
        try {
            return new PdfBook(f);
        } catch (Exception e) {
            return null;
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    public int pages() { return pages; }

    /** بيرسم صفحة واحدة بعرض معيّن بالبكسل. مينفعش يتنادى من أكتر من ثريد في نفس الوقت */
    public Bitmap render(int index, int widthPx) {
        PdfRenderer.Page p = null;
        try {
            if (index < 0 || index >= pages) return null;
            p = renderer.openPage(index);
            int w = Math.max(1, widthPx);
            int h = Math.max(1, Math.round(w * (float) p.getHeight() / (float) p.getWidth()));
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            bmp.eraseColor(Color.WHITE);
            p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            return bmp;
        } catch (Exception e) {
            return null;
        } catch (OutOfMemoryError e) {
            return null;
        } finally {
            if (p != null) {
                try { p.close(); } catch (Exception e) { }
            }
        }
    }

    public void close() {
        try { renderer.close(); } catch (Exception e) { }
        try { pfd.close(); } catch (Exception e) { }
    }
}
