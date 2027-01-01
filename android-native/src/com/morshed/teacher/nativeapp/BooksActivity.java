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
        findViewById(R.id.book1).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openReader("ar4-t1-student.pdf", getString(R.string.book_student_title), 154);
            }
        });
        findViewById(R.id.book2).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                openReader("ar4-t1-assmt.pdf", getString(R.string.book_assmt_title), 74);
            }
        });
    }

    private void openReader(String asset, String title, int pages) {
        Intent i = new Intent(this, ReaderActivity.class);
        i.putExtra(ReaderActivity.EXTRA_ASSET, asset);
        i.putExtra(ReaderActivity.EXTRA_TITLE, title);
        i.putExtra(ReaderActivity.EXTRA_PAGES, pages);
        startActivity(i);
    }
}
