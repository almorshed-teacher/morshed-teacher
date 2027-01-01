package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.content.res.AssetFileDescriptor;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;

/**
 * سيرفر محلي صغير على ١٢٧.٠.٠.١ بيفتح ملفات assets جوّه الـWebView.
 * كل الملفات على الجهاز نفسه، ومفيش أي اتصال بالنت.
 */
public class LocalServer {
    private final Context ctx;
    private final ServerSocket server;
    private volatile boolean running = true;

    public LocalServer(Context c) throws IOException {
        ctx = c.getApplicationContext();
        server = new ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"));
        Thread t = new Thread(new Runnable() {
            public void run() { loop(); }
        }, "local-assets");
        t.setDaemon(true);
        t.start();
    }

    public int port() { return server.getLocalPort(); }

    public void stop() {
        running = false;
        try { server.close(); } catch (Exception e) { }
    }

    private final java.util.concurrent.Semaphore slots = new java.util.concurrent.Semaphore(8);

    private void loop() {
        while (running) {
            final Socket s;
            try {
                s = server.accept();
            } catch (Exception e) {
                continue;
            }
            try { s.setSoTimeout(8000); } catch (Exception e) { }
            if (!slots.tryAcquire()) {
                try { s.close(); } catch (Exception e) { }
                continue;
            }
            Thread t = new Thread(new Runnable() {
                public void run() {
                    try { serve(s); } catch (Exception e) { }
                    finally {
                        try { s.close(); } catch (Exception e) { }
                        slots.release();
                    }
                }
            }, "local-assets-conn");
            t.setDaemon(true);
            t.start();
        }
    }

    private void serve(Socket s) throws IOException {
        InputStream in = new BufferedInputStream(s.getInputStream());
        String req = readLine(in);
        if (req == null) return;
        String line;
        while ((line = readLine(in)) != null && line.length() > 0) { }
        String[] p = req.split(" ");
        if (p.length < 2) return;

        String path = p[1];
        int qi = path.indexOf('?');
        if (qi >= 0) path = path.substring(0, qi);
        try { path = URLDecoder.decode(path, "UTF-8"); } catch (Exception e) { }
        while (path.startsWith("/")) path = path.substring(1);
        if (path.length() == 0) path = "reader.html";

        String asset = path.startsWith("book/") ? path.substring(5) : "web/" + path;

        OutputStream out = new BufferedOutputStream(s.getOutputStream(), 1 << 16);
        InputStream body = null;
        AssetFileDescriptor fd = null;
        byte[] buffered = null;
        long len = -1;
        try {
            long flen = fdLength(asset);
            if (flen >= 0) {
                fd = ctx.getAssets().openFd(asset);
                body = fd.createInputStream();
                len = flen;
            } else if (path.startsWith("book/")) {
                java.io.File f = new java.io.File(new java.io.File(ctx.getFilesDir(), "books"),
                        path.substring(5));
                body = new java.io.FileInputStream(f);
                len = f.length();
            } else {
                InputStream a = ctx.getAssets().open(asset);
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] b = new byte[1 << 15];
                int n;
                while ((n = a.read(b)) > 0) bo.write(b, 0, n);
                a.close();
                buffered = bo.toByteArray();
                len = buffered.length;
            }
        } catch (Exception e) {
            String msg = "not found";
            byte[] m = msg.getBytes("UTF-8");
            out.write(("HTTP/1.1 404 Not Found\r\nContent-Type: text/plain; charset=utf-8\r\nContent-Length: "
                    + m.length + "\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
            out.write(m);
            out.flush();
            return;
        }

        String head = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: " + mimeOf(path) + "\r\n"
                + "Content-Length: " + len + "\r\n"
                + "Accept-Ranges: none\r\n"
                + "Cache-Control: no-store\r\n"
                + "Connection: close\r\n\r\n";
        out.write(head.getBytes("UTF-8"));
        if (buffered != null) {
            out.write(buffered);
        } else {
            byte[] b = new byte[1 << 16];
            int n;
            while ((n = body.read(b)) > 0) out.write(b, 0, n);
        }
        out.flush();
        try { if (body != null) body.close(); } catch (Exception e) { }
        try { if (fd != null) fd.close(); } catch (Exception e) { }
    }

    private long fdLength(String asset) {
        AssetFileDescriptor a = null;
        try {
            a = ctx.getAssets().openFd(asset);
            return a.getLength();
        } catch (Exception e) {
            return -1;
        } finally {
            try { if (a != null) a.close(); } catch (Exception e) { }
        }
    }

    private static String readLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') break;
            if (c != '\r') sb.append((char) c);
            if (sb.length() > 4096) break;
        }
        if (c == -1 && sb.length() == 0) return null;
        return sb.toString();
    }

    private static String mimeOf(String path) {
        String p = path.toLowerCase();
        if (p.endsWith(".html") || p.endsWith(".htm")) return "text/html; charset=utf-8";
        if (p.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (p.endsWith(".css")) return "text/css; charset=utf-8";
        if (p.endsWith(".json")) return "application/json; charset=utf-8";
        if (p.endsWith(".pdf")) return "application/pdf";
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".jpg") || p.endsWith(".jpeg")) return "image/jpeg";
        if (p.endsWith(".svg")) return "image/svg+xml";
        if (p.endsWith(".ttf")) return "font/ttf";
        if (p.endsWith(".otf")) return "font/otf";
        if (p.endsWith(".woff")) return "font/woff";
        if (p.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }
}
