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
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.account_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SettingsActivity.class));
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
        if (e.length() < 10 || p.length() < 4) {
            status.setText(R.string.login_need);
            return;
        }
        status.setText(R.string.login_working);
        new Thread(new Runnable() {
            public void run() {
                final String err = Sync.signIn(LoginActivity.this, e, p);
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (err != null) { status.setText(err); return; }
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
        if (e.length() < 10 || p.length() < 6) {
            status.setText(R.string.login_need);
            return;
        }
        status.setText(R.string.login_working);
        new Thread(new Runnable() {
            public void run() {
                final String err = Sync.signUp(LoginActivity.this, e, Prefs.name(LoginActivity.this), p);
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (err != null) { status.setText(err); return; }
                        refresh();
                        doSync();
                    }
                });
            }
        }).start();
    }

    private void doSync() {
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
        if (in) {
            status.setText("متصل بحساب: " + Sync.email(this).replace("@teachers.morshed.app", "")
                    + "\nالمزامنة بتشتغل لوحدها لما يبقى فيه نت. التطبيق شغال عادي من غير نت.");
        } else {
            status.setText(Sync.configured(this) ? getString(R.string.login_local_only) : getString(R.string.login_off));
        }
    }
}
