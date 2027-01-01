package com.morshed.teacher.nativeapp;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

/**
 * أساس كل شاشات التطبيق:
 * - بيطبّق لغة التطبيق (عربي/إنجليزي) على الشاشة كلها كل مرة تظهر.
 * - بيوحّد اتجاه الشاشة يمين ← شمال زي ١٢٩٩ في اللغتين.
 */
public class BaseActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        } catch (Exception e) { }
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        refreshLang();
        applyReadMode();
    }

    /** «وضع القراءة» في ١٢٩٩ = طبقة سوداء شفافة ٢٦٪ على الشاشة كلها */
    private void applyReadMode() {
        try {
            android.view.ViewGroup root = (android.view.ViewGroup) findViewById(android.R.id.content);
            if (root == null) return;
            View dim = root.findViewWithTag("mr_dim");
            if (Prefs.readMode(this)) {
                if (dim == null) {
                    dim = new View(this);
                    dim.setTag("mr_dim");
                    dim.setBackgroundColor(0xFF000000);
                    dim.setAlpha(0.26f);
                    dim.setClickable(false);
                    dim.setFocusable(false);
                    root.addView(dim, new android.widget.FrameLayout.LayoutParams(
                            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                            android.widget.FrameLayout.LayoutParams.MATCH_PARENT));
                }
                dim.bringToFront();
            } else if (dim != null) {
                root.removeView(dim);
            }
        } catch (Exception e) { }
    }

    /** تطبيق اللغة على الشاشة الحالية — بينده تاني بعد أي تغيير في النصوص */
    protected void refreshLang() {
        try {
            Lang.apply(findViewById(android.R.id.content), this);
        } catch (Exception e) { }
    }

    /** نفس الشيء على أي View (شيت أو صف جديد) */
    protected void refreshLang(View v) {
        try {
            Lang.apply(v, this);
        } catch (Exception e) { }
    }
}
