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
        findViewById(R.id.btnForgot).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://wa.me/201212100188?text="
                                    + android.net.Uri.encode("نسيت كلمة السر — محتاج مساعدة في حساب مرشد المعلم"))));
                } catch (Exception e) {
                    Ui.toast(LoginActivity.this, "مش قادر أفتح واتساب");
                }
            }
        });

        email = (EditText) findViewById(R.id.loginEmail);
        pass = (EditText) findViewById(R.id.loginPass);
        status = (TextView) findViewById(R.id.loginStatus);
        btnSignIn = (TextView) findViewById(R.id.btnSignIn);
        btnSignUp = (TextView) findViewById(R.id.btnSignUp);
        btnSync = (TextView) findViewById(R.id.btnSync);
        btnSignOut = (TextView) findViewById(R.id.btnSignOut);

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
        final String e = Sync.normNum(email.getText().toString());
        final String p = pass.getText().toString();
        status.setVisibility(View.VISIBLE);
        if (e.length() < 10 || p.length() < 4) {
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
                            Ui.toast(LoginActivity.this, err);
                            return;
                        }
                        refresh();
                        doSync();
                    }
                });
            }
        }).start();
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
                            Ui.toast(LoginActivity.this, err);
                            return;
                        }
                        refresh();
                        doSync();
                    }
                });
            }
        }).start();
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
                        if (err1 == null && err2 == null) status.setText(R.string.sync_done);
                        else status.setText(err1 != null ? err1 : err2);
                    }
                });
            }
        }).start();
    }

    private void refresh() {
        boolean in = Sync.signedIn(this);
        btnSignIn.setVisibility(in ? View.GONE : View.VISIBLE);
        btnSignUp.setVisibility(in ? View.GONE : View.VISIBLE);
        email.setVisibility(in ? View.GONE : View.VISIBLE);
        pass.setVisibility(in ? View.GONE : View.VISIBLE);
        btnSync.setVisibility(in ? View.VISIBLE : View.GONE);
        btnSignOut.setVisibility(in ? View.VISIBLE : View.GONE);
        status.setVisibility(View.VISIBLE);
        if (in) {
            status.setText("متصل بحساب: " + Sync.email(this).replace("@teachers.morshed.app", "")
                    + "\nالمزامنة بتشتغل لوحدها لما يبقى فيه نت. التطبيق شغال عادي من غير نت.");
        } else {
            status.setText(Sync.configured(this) ? getString(R.string.login_local_only) : getString(R.string.login_off));
        }
    }
}
