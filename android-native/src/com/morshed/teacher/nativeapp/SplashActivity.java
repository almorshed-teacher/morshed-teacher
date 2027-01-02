package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class SplashActivity extends BaseActivity {
    private final Handler h = new Handler();
    private boolean navigated = false;
    /** لو فيه تحديث، بنستنى قرار المستخدم قبل ما ننقل للرئيسية */
    private boolean waitingUpdate = false;
    private long dlId = -1;
    /** أقصى وقت نقعد فيه على السبلاش لو التهيئة اتأخرت (٨٠٠ مللي) */
    private static final long MAX_WAIT_MS = 800;
    private final Runnable go = new Runnable() {
        public void run() {
            if (navigated) return;
            navigated = true;
            // أول تشغيل: شاشة الأذونات الأول، وبعدها الرئيسية
            // تنضيف: لو فيه جلسة محفوظة بقت بايظة، نشيلها عشان ما نعلقش على شاشة دخول ميتة
            try {
                if (Sync.signedIn(SplashActivity.this)) {
                    new Thread(new Runnable() {
                        public void run() {
                            try {
                                if (!Sync.sessionValid(SplashActivity.this)) {
                                    Sync.signOut(SplashActivity.this);
                                }
                            } catch (Exception e) { }
                        }
                    }).start();
                }
            } catch (Exception e) { }
            // إعادة الطلب في كل فتحة: لو أي إذن ناقص نرجّع شاشة الأذونات (وفيها «مش دلوقتي»)
            boolean permsDone = Prefs.permOnboarded(SplashActivity.this) && Perms.critical(SplashActivity.this);
            Class<?> next = permsDone ? HomeActivity.class : PermissionsActivity.class;
            startActivity(new Intent(SplashActivity.this, next));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);
        Ui.fonts(findViewById(android.R.id.content), this);

        View tile = findViewById(R.id.splashTile);
        tile.setAlpha(0f);
        tile.setScaleX(0.82f);
        tile.setScaleY(0.82f);
        tile.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(520)
                .setInterpolator(new DecelerateInterpolator()).start();

        View name = findViewById(R.id.splashName);
        View tag = findViewById(R.id.splashSpin);
        name.setAlpha(0f);
        tag.setAlpha(0f);
        name.animate().alpha(1f).setDuration(500).setStartDelay(180).start();
        tag.animate().alpha(1f).setDuration(500).setStartDelay(320).start();

        playVideo();

        // مش مدة ثابتة: بننتظر التهيئة (تجديد الجلسة) وننتقل أول ما تخلص،
        // وبحد أقصى ٨٠٠ مللي عشان ما نعلقش لو الشبكة اتأخرت
        h.postDelayed(new Runnable() {
            public void run() { if (!waitingUpdate) go.run(); }
        }, MAX_WAIT_MS);
        new Thread(new Runnable() {
            public void run() {
                warmUp();
                runOnUiThread(new Runnable() {
                    public void run() { if (!waitingUpdate) go.run(); }
                });
            }
        }).start();
        checkUpdate();
    }


    /** التهيئة: لو فيه جلسة محفوظة، نتأكد إنها صالحة ونجددها لو محتاجة */
    private void warmUp() {
        try {
            if (Sync.signedIn(this)) Sync.ensureSession(this);
        } catch (Exception e) { }
    }

    // ===== شريط التحديث الذاتي (زي تطبيقات ١xBet): بنقرا version.json قبل الدخول =====
    private void checkUpdate() {
        Update.check(this, new Update.Cb() {
            public void done(final int code, final String name, final String apk, String notes, String error) {
                if (error != null || code <= Ui.versionCode(SplashActivity.this)) return;
                runOnUiThread(new Runnable() {
                    public void run() { showUpdate(code, name, apk); }
                });
            }
        });
    }

    private void showUpdate(final int code, final String name, final String apk) {
        waitingUpdate = true;
        final View box = findViewById(R.id.updateBox);
        if (box == null) { waitingUpdate = false; go.run(); return; }
        box.setVisibility(View.VISIBLE);
        final android.widget.TextView meta = (android.widget.TextView) findViewById(R.id.updMeta);
        meta.setText("النسخة " + (name.length() == 0 ? Ui.ar(String.valueOf(code)) : Ui.ar(name)));
        final android.widget.TextView goBtn = (android.widget.TextView) findViewById(R.id.updGo);
        android.widget.TextView skip = (android.widget.TextView) findViewById(R.id.updSkip);

        // الحجم بييجي من هيدر الـAPK
        new Thread(new Runnable() {
            public void run() {
                final String sz = sizeOf(Update.PAGE_URL + apk);
                if (sz == null) return;
                runOnUiThread(new Runnable() {
                    public void run() { meta.setText(meta.getText() + " · " + sz); }
                });
            }
        }).start();

        goBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                goBtn.setEnabled(false);
                goBtn.setText("جاري التحميل…");
                startDownload(apk, goBtn);
            }
        });
        skip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                box.setVisibility(View.GONE);
                waitingUpdate = false;
                go.run();
            }
        });
    }

    private String sizeOf(String url) {
        try {
            java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            c.setRequestMethod("HEAD");
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            long n = c.getContentLength();
            c.disconnect();
            if (n <= 0) return null;
            return String.format(java.util.Locale.US, "%.1f ميجا", n / 1048576.0);
        } catch (Exception e) { return null; }
    }

    private void startDownload(String apk, final android.widget.TextView goBtn) {
        try {
            android.app.DownloadManager dm = (android.app.DownloadManager)
                    getSystemService(android.content.Context.DOWNLOAD_SERVICE);
            android.app.DownloadManager.Request r =
                    new android.app.DownloadManager.Request(android.net.Uri.parse(Update.PAGE_URL + apk));
            r.setTitle("مرشد المعلم");
            r.setDescription("تحديث التطبيق");
            r.setNotificationVisibility(
                    android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalFilesDir(this, android.os.Environment.DIRECTORY_DOWNLOADS, apk);
            dlId = dm.enqueue(r);
            pollDownload(dm, goBtn);
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أبدأ التحميل — جرّب تاني");
            goBtn.setEnabled(true);
            goBtn.setText("تحديث");
        }
    }

    private void pollDownload(final android.app.DownloadManager dm, final android.widget.TextView goBtn) {
        h.postDelayed(new Runnable() {
            public void run() {
                try {
                    android.app.DownloadManager.Query q = new android.app.DownloadManager.Query();
                    q.setFilterById(dlId);
                    android.database.Cursor cur = dm.query(q);
                    if (cur != null && cur.moveToFirst()) {
                        int idxS = cur.getColumnIndex(android.app.DownloadManager.COLUMN_STATUS);
                        int idxD = cur.getColumnIndex(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR);
                        int idxT = cur.getColumnIndex(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES);
                        int st = cur.getInt(idxS);
                        long dn = cur.getLong(idxD), tt = cur.getLong(idxT);
                        cur.close();
                        if (st == android.app.DownloadManager.STATUS_SUCCESSFUL) {
                            goBtn.setText("تثبيت");
                            install(dm);
                            return;
                        }
                        if (st == android.app.DownloadManager.STATUS_FAILED) {
                            goBtn.setEnabled(true);
                            goBtn.setText("تحديث");
                            Ui.toast(SplashActivity.this, "التحميل فشل — جرّب تاني");
                            return;
                        }
                        if (tt > 0) {
                            goBtn.setText("جاري التحميل " + (int) (dn * 100 / tt) + "٪");
                        }
                    } else if (cur != null) cur.close();
                } catch (Exception e) { }
                pollDownload(dm, goBtn);
            }
        }, 700);
    }

    private void install(android.app.DownloadManager dm) {
        try {
            android.net.Uri u = dm.getUriForDownloadedFile(dlId);
            android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_VIEW);
            i.setDataAndType(u, "application/vnd.android.package-archive");
            i.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Ui.toast(this, "افتح التنزيلات ودوس على الملف عشان تثبّت");
        }
    }

    @Override
    protected void onDestroy() {
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /** فيديو السبلاش بتاع ١٢٩٩ — بيغطي الشاشة، ولو مش اشتغل بيفضل الشكل العادي */
    private void playVideo() {
        try {
            final android.widget.VideoView v = (android.widget.VideoView) findViewById(R.id.splashVideo);
            final View center = findViewById(R.id.splashCenter);
            android.net.Uri u = android.net.Uri.parse(
                    "android.resource://" + getPackageName() + "/" + R.raw.splash_flat);
            v.setOnPreparedListener(new android.media.MediaPlayer.OnPreparedListener() {
                public void onPrepared(android.media.MediaPlayer mp) {
                    try {
                        mp.setVolume(0f, 0f);
                        mp.setLooping(false);
                        mp.setVideoScalingMode(android.media.MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    } catch (Exception e) { }
                    v.setVisibility(View.VISIBLE);
                    center.setVisibility(View.GONE);
                    v.start();
                }
            });
            v.setVideoURI(u);
        } catch (Exception e) { }
    }
}
