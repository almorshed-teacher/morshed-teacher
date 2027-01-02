package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

/** الحساب والمزامنة — نفس حساب الموقع (إيميل + باسورد)، والتطبيق شغال عادي من غير حساب */
public class LoginActivity extends BaseActivity {
    private EditText email, pass;
    private TextView status, btnSignIn, btnSignUp, btnSync, btnSignOut;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);
        Ui.fonts(findViewById(android.R.id.content), this);
        // عين كلمة السر زي ١٢٩٩
        findViewById(R.id.btnEye).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                boolean hidden = pass.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod;
                pass.setTransformationMethod(hidden
                        ? android.text.method.HideReturnsTransformationMethod.getInstance()
                        : android.text.method.PasswordTransformationMethod.getInstance());
                ((android.widget.ImageView) findViewById(R.id.eyeIcon))
                        .setColorFilter(hidden ? 0xFF0F8B82 : 0xFF9BBEBB);
            }
        });
        // «نسيت كلمة السر» → شاشة إعادة تعيين جوه التطبيق (مش لينك واتساب)
        findViewById(R.id.btnForgot).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, ResetActivity.class));
            }
        });

        email = (EditText) findViewById(R.id.loginEmail);
        pass = (EditText) findViewById(R.id.loginPass);
        status = (TextView) findViewById(R.id.loginStatus);
        btnSignIn = (TextView) findViewById(R.id.btnSignIn);
        btnSignUp = (TextView) findViewById(R.id.btnSignUp);
        btnSync = (TextView) findViewById(R.id.btnSync);
        btnSignOut = (TextView) findViewById(R.id.btnSignOut);

        // لو فيه جلسة محفوظة: نتأكد منها ونروح الرئيسية على طول — مش شاشة دخول
        // (إلا لو المستخدم فتح «الحساب» عن قصد من شيت المزيد)
        boolean onPurpose = getIntent() != null && getIntent().getBooleanExtra("account", false);
        if (Sync.signedIn(this) && !onPurpose) {
            status.setVisibility(View.VISIBLE);
            status.setText("بنتأكد من حسابك…");
            new Thread(new Runnable() {
                public void run() {
                    final boolean ok = Sync.sessionValid(LoginActivity.this);
                    runOnUiThread(new Runnable() {
                        public void run() {
                            if (ok) {
                                Intent home = new Intent(LoginActivity.this, HomeActivity.class);
                                home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(home);
                                finish();
                            } else {
                                Sync.signOut(LoginActivity.this);
                                refresh();
                            }
                        }
                    });
                }
            }).start();
        }

        btnSignIn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doSignIn(); }
        });
        btnSignUp.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doSignUp(); }
        });
        btnSync.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doSync(); }
        });
        btnSignOut.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Sync.signOut(LoginActivity.this);
                refresh();
                Ui.toast(LoginActivity.this, "اتسجلت خروج");
            }
        });
        refresh();
    }

    private void doSignIn() {
        final String e = email.getText().toString().trim();
        final String p = pass.getText().toString();
        status.setVisibility(View.VISIBLE);
        boolean okId = Sync.looksLikeEmail(e) ? e.length() > 5 : Sync.normNum(e).length() >= 10;
        if (!okId || p.length() < 4) {
            status.setText(R.string.login_need);
            Ui.toast(this, getString(R.string.login_need));
            return;
        }
        status.setText(R.string.login_working);
        new Thread(new Runnable() {
            public void run() {
                final String err = Sync.signIn(LoginActivity.this, e, p);
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (err != null) {
                            status.setVisibility(View.VISIBLE);
                            status.setText(err + "\n" + getString(R.string.login_try_signup));
                            showFail("مش قادر أدخّل", err);
                            return;
                        }
                        // الدخول نجح — نروح للرئيسية على طول (مش نقعد على شاشة الدخول)
                        Ui.toast(LoginActivity.this, "تم الدخول");
                        Intent home = new Intent(LoginActivity.this, HomeActivity.class);
                        home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(home);
                        finish();
                    }
                });
            }
        }).start();
    }

    /** رسالة فشل واضحة — نافذة مش سطر صغير ممكن ميتشافش */
    private void showFail(String title, String msg) {
        try {
            new android.app.AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage(msg + "\n\nالرقم اللي اتبعت: " + Sync.identifier(email.getText().toString().trim()))
                    .setPositiveButton("تمام", null)
                    .show();
        } catch (Exception e) { }
    }

    private void doSignUp() {
        final String e = Sync.normNum(email.getText().toString());
        final String p = pass.getText().toString();
        status.setVisibility(View.VISIBLE);
        if (e.length() < 10 || p.length() < 6) {
            status.setText(R.string.login_need);
            Ui.toast(this, getString(R.string.login_need));
            return;
        }
        status.setText(R.string.login_working);
        new Thread(new Runnable() {
            public void run() {
                final String err = Sync.signUp(LoginActivity.this, e, Prefs.name(LoginActivity.this), p);
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (err != null) {
                            status.setVisibility(View.VISIBLE);
                            status.setText(err);
                            showFail("مش قادر أعمل الحساب", err);
                            return;
                        }
                        // حساب جديد: نكمّل بيانات المعلم (تخصص/نوع/نظام عمل) زي ١٢٩٩
                        if (!Prefs.setupDone(LoginActivity.this)) {
                            startActivity(new Intent(LoginActivity.this, SetupActivity.class));
                            finish();
                            return;
                        }
                        refresh();
                        doSync();
                    }
                });
            }
        }).start();
    }

    private String lastSyncText() {
        try {
            long t = Prefs.p(this).getLong("synced_at", 0);
            if (t <= 0) return "دلوقتي";
            java.text.SimpleDateFormat f =
                    new java.text.SimpleDateFormat("h:mm a", new java.util.Locale("ar", "EG"));
            return f.format(new java.util.Date(t));
        } catch (Exception e) { return "دلوقتي"; }
    }

    private void doSync() {
        status.setVisibility(View.VISIBLE);
        status.setText(R.string.sync_working);
        new Thread(new Runnable() {
            public void run() {
                final String err1 = Sync.pull(LoginActivity.this);
                final String err2 = Sync.push(LoginActivity.this);
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (err1 == null && err2 == null) {
                            status.setText("اتزامنت البيانات ✓ آخر مزامنة "
                                    + lastSyncText());
                        } else status.setText(err1 != null ? err1 : err2);
                    }
                });
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (btnSignIn != null) refresh();
    }

    /** فتح واتساب الدعم مباشرة من غير نافذة اختيار التطبيق */
    private void openWhatsApp() {
        String num = "201212100188";
        String txt = "نسيت كلمة السر — محتاج مساعدة في حساب مرشد المعلم";
        try {
            Intent wa = new Intent(Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://wa.me/" + num + "?text="
                            + android.net.Uri.encode(txt)));
            wa.setPackage("com.whatsapp");
            startActivity(wa);
            return;
        } catch (Exception e) { }
        try {
            Intent wa2 = new Intent(Intent.ACTION_VIEW,
                    android.net.Uri.parse("whatsapp://send?phone=" + num + "&text="
                            + android.net.Uri.encode(txt)));
            wa2.setPackage("com.whatsapp");
            startActivity(wa2);
            return;
        } catch (Exception e) { }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://wa.me/" + num + "?text="
                            + android.net.Uri.encode(txt))));
        } catch (Exception e) {
            Ui.toast(LoginActivity.this, "مش قادر أفتح واتساب");
        }
    }

    private void hide(int id, boolean hidden) {
        try {
            View v = findViewById(id);
            if (v != null) v.setVisibility(hidden ? View.GONE : View.VISIBLE);
        } catch (Exception e) { }
    }

    private void refresh() {
        boolean in = Sync.signedIn(this);
        btnSignIn.setVisibility(in ? View.GONE : View.VISIBLE);
        btnSignUp.setVisibility(in ? View.GONE : View.VISIBLE);
        email.setVisibility(in ? View.GONE : View.VISIBLE);
        pass.setVisibility(in ? View.GONE : View.VISIBLE);
        btnSync.setVisibility(in ? View.VISIBLE : View.GONE);
        btnSignOut.setVisibility(in ? View.VISIBLE : View.GONE);
        // في حالة «داخل»: نخفي عناوين الحقول وزرار النسيان والعين — الشكل يبقى واضح مش نص فاضي
        hide(R.id.lblId, in);
        hide(R.id.lblPass, in);
        hide(R.id.btnForgot, in);
        hide(R.id.btnEye, in);
        if (in) {
            status.setVisibility(View.VISIBLE);
            status.setText("إنت داخل بحسابك بالفعل. تقدر تروح الرئيسية أو تسجّل خروج.");
            // نتأكد إن الجلسة لسه شغالة — لو خلصت نرجّع شاشة الدخول
            new Thread(new Runnable() {
                public void run() {
                    final boolean ok = Sync.sessionValid(LoginActivity.this);
                    if (!ok) runOnUiThread(new Runnable() {
                        public void run() {
                            Sync.signOut(LoginActivity.this);
                            refresh();
                        }
                    });
                }
            }).start();
        }
        status.setVisibility(View.VISIBLE);
        if (in) {
            status.setText("متصل بحساب: " + Sync.email(this).replace("@teachers.morshed.app", "")
                    + "\nالمزامنة بتشتغل لوحدها لما يبقى فيه نت. التطبيق شغال عادي من غير نت.");
        } else {
            status.setText(Sync.configured(this) ? getString(R.string.login_local_only) : getString(R.string.login_off));
        }
    }
}
