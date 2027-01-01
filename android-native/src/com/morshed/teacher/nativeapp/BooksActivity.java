package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/** كتب الوزارة */
public class BooksActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_books);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.books_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(BooksActivity.this, SettingsActivity.class));
            }
        });
        View.OnClickListener reader = new View.OnClickListener() {
            public void onClick(View v) { Ui.toast(BooksActivity.this, getString(R.string.reader_soon)); }
        };
        findViewById(R.id.book1).setOnClickListener(reader);
        findViewById(R.id.book2).setOnClickListener(reader);
    }
}
