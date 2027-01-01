package com.morshed.teacher.nativeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** فصولك — عرض الفصول المحفوظة، اختيار الفصل، تعديله وحذفه، وإضافة فصل جديد */
public class ClassesActivity extends BaseActivity {
    private LinearLayout box;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list);
        Ui.fonts(findViewById(android.R.id.content), this);
        ((TextView) findViewById(R.id.pageTitle)).setText(R.string.classes_title);
        ((TextView) findViewById(R.id.pageSub)).setText(Ui.subLine(this));
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(ClassesActivity.this, SettingsActivity.class));
            }
        });
        box = (LinearLayout) findViewById(R.id.listBox);
        build();
    }

    private void build() {
        box.removeAllViews();
        List<String> list = Prefs.classLines(this);

        if (list.isEmpty()) {
            Rows.add(this, box, R.drawable.ic_classes,
                    getString(R.string.no_classes), getString(R.string.add_first), false);
        }

        for (int i = 0; i < list.size(); i++) {
            String[] f = list.get(i).split("\\|");
            if (f.length < 3) continue;
            int stage, sub, grade;
            try {
                stage = Integer.parseInt(f[0]);
                sub = Integer.parseInt(f[1]);
                grade = Integer.parseInt(f[2]);
            } catch (Exception e) { continue; }
            final int index = i, st = stage, sb = sub, gr = grade;

            View row = LayoutInflater.from(this).inflate(R.layout.row_card, box, false);
            ((ImageView) row.findViewById(R.id.rowIcon)).setImageResource(R.drawable.ic_classes);
            String subName = Lang.t(this, Ui.SUBJECTS[Math.max(0, Math.min(Ui.SUBJECTS.length - 1, sub))]);
            String meta = Lang.on(this)
                    ? "Grade " + Ui.gradeNameFor(this, grade) + " " + Lang.t(this, stage == 2 ? "الإعدادية" : "الابتدائية")
                    : "الصف " + Ui.gradeNameFor(this, grade) + " " + (stage == 2 ? "الإعدادي" : "الابتدائي");
            ((TextView) row.findViewById(R.id.rowName)).setText(subName);
            ((TextView) row.findViewById(R.id.rowMeta)).setText(meta);
            row.findViewById(R.id.rowGo).setVisibility(View.GONE);

            TextView edit = smallButton(getString(R.string.edit), 0xFF00877E);
            edit.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { editClass(index, st, sb, gr); }
            });
            TextView del = smallButton("✕", 0xFF3F6E72);
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { confirmDelete(index); }
            });
            ((LinearLayout) row).addView(edit);
            ((LinearLayout) row).addView(del);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Prefs.setStage(ClassesActivity.this, st);
                    Prefs.setSubject(ClassesActivity.this, sb);
                    Prefs.setGrade(ClassesActivity.this, gr);
                    Ui.toast(ClassesActivity.this, getString(R.string.class_selected));
                    build();
                }
            });
            box.addView(row);
            Ui.fonts(row, this);
        }

        View add = Rows.add(this, box, R.drawable.ic_plus, getString(R.string.add_class), "", true);
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Prefs.setEditClass(ClassesActivity.this, -1);
                startActivity(new Intent(ClassesActivity.this, PickActivity.class));
            }
        });

        Ui.fonts(box, this);
        refreshLang(box);
    }

    private TextView smallButton(String text, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(13);
        int pad = (int) (8 * getResources().getDisplayMetrics().density);
        t.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart((int) (4 * getResources().getDisplayMetrics().density));
        t.setLayoutParams(lp);
        t.setClickable(true);
        return t;
    }

    private void editClass(int index, int stage, int sub, int grade) {
        Prefs.setEditClass(this, index);
        Prefs.setStage(this, stage);
        Prefs.setSubject(this, sub);
        Prefs.setGrade(this, grade);
        startActivity(new Intent(this, SubjectsActivity.class));
    }

    private void confirmDelete(final int index) {
        new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.delete)
                .setMessage(R.string.delete_class_ask)
                .setPositiveButton(R.string.delete, new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        Prefs.removeClass(ClassesActivity.this, index);
                        Ui.toast(ClassesActivity.this, getString(R.string.class_deleted));
                        Sync.background(ClassesActivity.this);
                        build();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }
}
