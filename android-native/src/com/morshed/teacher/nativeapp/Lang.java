package com.morshed.teacher.nativeapp;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import java.util.HashMap;

/**
 * تبديل لغة التطبيق عربي / إنجليزي — نفس سلوك ١٢٩٩.
 * النص العربي هو الأصل، والترجمة بتتطبق على الشاشة كلها لما اللغة تبقى إنجليزي،
 * وبترجع عربي تاني لما تتقفل.
 */
public class Lang {
    private static HashMap<String, String> M;

    private static HashMap<String, String> map() {
        if (M != null) return M;
        HashMap<String, String> m = new HashMap<String, String>();
        m.put(" · اختر الصف", " · pick the grade");
        m.put("PDF · ٢٤ صفحة · شرح وتدريبات", "PDF · 24 pages · lessons & drills");
        m.put("أبريل", "April");
        m.put("أداءات الأسبوع وحلولها", "The week's performance and its solutions");
        m.put("أستاذ", "Mr.");
        m.put("أستاذ - ", "Mr. ");
        m.put("أغسطس", "August");
        m.put("أقسام المادة", "Subject sections");
        m.put("أكتوبر", "October");
        m.put("أنشطة التوكاتسو", "Tokkatsu activities");
        m.put("أيام العمل", "Working days");
        m.put("إجابة الأداءات", "Solve the performance");
        m.put("إجابة التقييم", "Solve the test");
        m.put("إجازات سنة ٢٠٢٧ · متوقعة لحد ما تنزل رسميًا", "2027 holidays · expected until officially announced");
        m.put("إعدادات التطبيق", "App settings");
        m.put("إلغاء", "Cancel");
        m.put("إنشاء حساب جديد", "Create a new account");
        m.put("ابدأ باختيار المرحلة الدراسية", "Start by picking the school stage");
        m.put("ابعت الطلب على واتساب", "Send the request on WhatsApp");
        m.put("اتحذف الفصل", "Class deleted");
        m.put("اتختار الفصل", "Class selected");
        m.put("اتزامنت البيانات", "Data synced");
        m.put("اختار المرحلة", "Pick the stage");
        m.put("اختر المادة الدراسية", "Pick the subject");
        m.put("اختر فصولك", "Pick your classes");
        m.put("اختيار", "Select");
        m.put("اسمك على الملزمة", "Your name on the booklet");
        m.put("اضغط", "Tap");
        m.put("اضغط على الرقم للاتصال", "Tap a number to call");
        m.put("اضغط على الصورة لتكبيرها", "Tap the image to enlarge it");
        m.put("اعمل شهادة تقدير لتلميذ واطبعها", "Make a certificate for a student and print it");
        m.put("اكتب إيميل وباسورد صحيحين", "Enter a valid phone and password");
        m.put("اكتب اسمك كما تحب أن يظهر على الملزمة", "Type your name as you want it printed");
        m.put("الأحد", "Sunday");
        m.put("الأداء الصفي والمنزلي اليومي\\nاللغة العربية · الصف الثاني الابتدائي · الترم الأول", "Daily class and home performance\\nArabic · Grade 2 Primary · Term 1");
        m.put("الأداءات", "Performance");
        m.put("الأداءات اليومية", "Daily performance");
        m.put("الأداءات والتقييمات — الترم الأول ٢٠٢٦/٢٠٢٧", "Performance & assessments — Term 1 2026/2027");
        m.put("الأربع", "Wednesday");
        m.put("الأربعاء", "Wednesday");
        m.put("الأسبوع الأول", "Week 1");
        m.put("الأول", "First");
        m.put("الأولى", "Period 1");
        m.put("الإجازات والعطلات الرسمية", "Holidays & official days off");
        m.put("الإذاعة المدرسية", "School radio");
        m.put("الإشعارات", "Notifications");
        m.put("الإعدادي", "Preparatory");
        m.put("الإعدادية", "Preparatory");
        m.put("الإيميل", "Phone number");
        m.put("الابتدائي", "Primary");
        m.put("الابتدائية", "Primary");
        m.put("الاتنين", "Monday");
        m.put("الاثنين", "Monday");
        m.put("الاسم", "Name");
        m.put("الاسم على الملزمة", "Your name on the booklet");
        m.put("الباسورد", "Password");
        m.put("التالتة", "Period 3");
        m.put("التالي", "Next");
        m.put("التانية", "Period 2");
        m.put("التحضير", "Lesson prep");
        m.put("التحضير اليومي", "Daily preparation");
        m.put("التحضير اليومي ونماذج الدفتر", "Daily preparation and notebook templates");
        m.put("التربية البدنية والصحية", "Physical & health education");
        m.put("التربية الدينية الإسلامية", "Islamic religious education");
        m.put("التربية الفنية", "Art education");
        m.put("التربية الموسيقية", "Music education");
        m.put("الترم", "Term");
        m.put("الترم ", "Term ");
        m.put("التطبيق شغال على الجهاز وحده. سجّل دخول بنفس إيميل وباسورد الموقع عشان بياناتك تتزامن، ولو مفيش نت كل حاجة بتفضل محفوظة على الجهاز.", "The app works on this device alone. Sign in with the same phone and password as the website so your data syncs; without internet everything stays saved on the device.");
        m.put("التقييم", "Test");
        m.put("التقييم الأسبوعي", "Weekly assessment");
        m.put("التلات", "Tuesday");
        m.put("الثالث", "Third");
        m.put("الثاني", "Second");
        m.put("الثلاثاء", "Tuesday");
        m.put("الجمعة", "Friday");
        m.put("الحساب والمزامنة", "Account & sync");
        m.put("الحصة ", "Period ");
        m.put("الحصة الأولى", "Period 1");
        m.put("الحصة الثالثة", "Period 3");
        m.put("الحصة الثانية", "Period 2");
        m.put("الحصة الخامسة", "Period 5");
        m.put("الحصة الرابعة", "Period 4");
        m.put("الحصة السابعة", "Period 7");
        m.put("الحصة السادسة", "Period 6");
        m.put("الخامس", "Fifth");
        m.put("الخامسة", "Period 5");
        m.put("الخميس", "Thursday");
        m.put("الدراسات الاجتماعية", "Social studies");
        m.put("الدرجات والمواظبة", "Grades & attendance");
        m.put("الدعم الفني والمقترحات", "Support & feedback");
        m.put("الرئيسية", "Home");
        m.put("الرابع", "Fourth");
        m.put("الرابعة", "Period 4");
        m.put("الرسمية", "Official");
        m.put("الرياضيات", "Mathematics");
        m.put("السابعة", "Period 7");
        m.put("السابق", "Previous");
        m.put("السادس", "Sixth");
        m.put("السادسة", "Period 6");
        m.put("السبت", "Saturday");
        m.put("الصف", "Grade");
        m.put("الصف ", "Grade ");
        m.put("العام الدراسي ٢٠٢٦ / ٢٠٢٧", "School year 2026 / 2027");
        m.put("العلوم", "Science");
        m.put("القارئ هيتضاف في المرحلة الجاية", "The reader will be added in the next stage");
        m.put("الكل", "All");
        m.put("اللغة الإنجليزية", "English");
        m.put("اللغة العربية", "Arabic");
        m.put("اللغة العربية · الصف الثاني الابتدائي · الترم الأول", "Arabic · Grade 2 Primary · Term 1");
        m.put("اللغة العربية · الصف الرابع الابتدائي · الترم الأول", "Arabic · Grade 4 Primary · Term 1");
        m.put("المادة", "Subject");
        m.put("المرحلة ", "Stage ");
        m.put("المرحلة الإعدادية", "Preparatory stage");
        m.put("المرحلة الابتدائية", "Primary stage");
        m.put("المزامنة مش متظبطة في النسخة دي. التطبيق شغال على الجهاز وحده.", "Sync is not set up in this version. The app works on the device alone.");
        m.put("المزيد", "More");
        m.put("املأ جدولك", "Fill your timetable");
        m.put("باسورد حساب الموقع", "Your website account password");
        m.put("بجهّز الكتاب…", "Preparing the book…");
        m.put("بيتحمّل…", "Loading…");
        m.put("بيدخل…", "Signing in…");
        m.put("بيزامن…", "Syncing…");
        m.put("تجربة", "Trial");
        m.put("تحديث التطبيق", "Update app");
        m.put("تخصصك", "Your specialty");
        m.put("تربية دينية", "Religious education");
        m.put("تسجيل الخروج", "Sign out");
        m.put("تسجيل خروج", "Sign out");
        m.put("تعديل", "Edit");
        m.put("تعديل الفصل", "Edit the class");
        m.put("تغيير اللغة", "Change language");
        m.put("تغيير كلمة السر", "Change password");
        m.put("تقييم الأسبوع وحلوله", "The week's test and its solutions");
        m.put("تكنولوجيا الاتصال والمعلومات", "ICT");
        m.put("تليجرام", "Telegram");
        m.put("تم", "Done");
        m.put("تواصل معنا عبر", "Contact us on");
        m.put("توزيعة المرشد", "Morshed plan");
        m.put("توزيعة المرشد — الترم الأول", "Morshed plan — Term 1");
        m.put("توزيعة المنهج", "Curriculum plan");
        m.put("توزيعة الوزارة", "Ministry plan");
        m.put("توزيعة الوزارة وتوزيعة المرشد", "Ministry plan and Morshed plan");
        m.put("توزيعة وزارة اللغة العربية — الترم الأول", "Ministry of Education Arabic plan — Term 1");
        m.put("جدولك", "My timetable");
        m.put("جرّب تطبيق «مرشد المعلم» — تحضير الدروس وملازم اللغة العربية:\nhttps://almorshed-teacher.github.io/morshed-teacher/", "Try «Morshed Teacher» — lesson prep and Arabic booklets:\\nhttps://almorshed-teacher.github.io/morshed-teacher/");
        m.put("حاول تاني", "Try again");
        m.put("حجم الخط", "Font size");
        m.put("حذف", "Delete");
        m.put("حذف الفصل", "Delete the class");
        m.put("حول التطبيق", "About");
        m.put("خطة المرشد", "Morshed plan");
        m.put("دخول", "Sign in");
        m.put("دوس في أي مكان للرجوع", "Tap anywhere to go back");
        m.put("ديسمبر", "December");
        m.put("راسلنا", "Contact us");
        m.put("رجوع", "Back");
        m.put("رقم الموبايل", "Mobile number");
        m.put("زورنا", "Visit us");
        m.put("سبتمبر", "September");
        m.put("ستظهر بمجرد إضافتها", "It will appear as soon as it is added");
        m.put("سجلات الرصد", "Grades & attendance");
        m.put("سجلات الرصد محتاجة إنترنت عشان تفتح. وصّل النت وجرّب تاني.", "Grades & attendance needs internet. Connect and try again.");
        m.put("شارك التطبيق", "Share the app");
        m.put("شهادة التقدير", "Certificate of appreciation");
        m.put("شهادة التقدير بتفتح من الموقع، فمحتاجة إنترنت. وصّل النت وجرّب تاني.", "The certificate opens from the website, so it needs internet. Connect and try again.");
        m.put("ص", "P");
        m.put("صباح الخير", "Good morning");
        m.put("صفحة %1$s من %2$s", "Page %1$s of %2$s");
        m.put("ضبط", "Settings");
        m.put("ضيف فصل", "Add class");
        m.put("ضيف فصولك الأول", "Add your classes first");
        m.put("طلب الملزمة", "Booklet request");
        m.put("عدد أيام العمل", "Number of working days");
        m.put("عدل جدولك", "Edit your timetable");
        m.put("عدل فصولك", "Edit your classes");
        m.put("فاضي", "Empty");
        m.put("فبراير", "February");
        m.put("فصولك", "My classes");
        m.put("قسم اللغة العربية", "Arabic department");
        m.put("قفل الأصوات", "Mute sounds");
        m.put("كتاب الأداءات والتقييمات — الترم الأول", "Performance & assessments book — Term 1");
        m.put("كتاب الطالب — الترم الأول", "Student book — Term 1");
        m.put("كتاب الطالب — الترم الأول ٢٠٢٦/٢٠٢٧", "Student book — Term 1 2026/2027");
        m.put("كتب الوزارة", "Ministry books");
        m.put("كتب الوزارة بتفتح من الموقع، فمحتاجة إنترنت. وصّل النت وجرّب تاني.", "Ministry books open from the website, so they need internet. Connect and try again.");
        m.put("كل أدوات المعلم المشتركة", "All shared teacher tools");
        m.put("لسه فاضية", "Still empty");
        m.put("لسه مختارش فصولك", "No classes yet");
        m.put("لغة عربية", "Arabic");
        m.put("للتواصل تليفونيًا", "Call us");
        m.put("م", "M");
        m.put("مارس", "March");
        m.put("ماسنجر", "Messenger");
        m.put("مايو", "May");
        m.put("مجالات", "Activities");
        m.put("مرشد المعلم", "Morshed Teacher");
        m.put("مرشد المعلم (أصلية)", "Morshed Teacher (Native)");
        m.put("مزامنة الآن", "Sync now");
        m.put("مساء الخير", "Good evening");
        m.put("مسح الحصة", "Clear the period");
        m.put("مش قادرين نحمّل الصفحة. دوس لتجربة تاني", "Could not load the page. Tap to try again");
        m.put("مش قادرين نحمّل الصور. اتأكد من النت وجرّب تاني", "Could not load the images. Check your connection and try again");
        m.put("معلم اللغة العربية", "Arabic language teacher");
        m.put("مفيش تحضير لليوم ده", "No preparation for this day");
        m.put("مفيش حصص النهاردة", "No lessons today");
        m.put("مفيش فصول محفوظة", "No saved classes");
        m.put("مفيش نت", "No internet");
        m.put("ملزمة الترم — طلب على واتساب", "Term booklet — request on WhatsApp");
        m.put("ملزمة المرشد", "Morshed booklet");
        m.put("نسخة 19", "Version 19");
        m.put("نغمة الرنة", "Ringtone");
        m.put("نفس إيميل حساب الموقع", "Same phone as your website account");
        m.put("نماذج أغلفة دفتر التحضير", "Printable prep-cover templates");
        m.put("نماذج كشكول التحضير للطباعة", "Printable prep-notebook templates");
        m.put("نماذج لغلاف التحضير للطباعة", "Printable prep-cover templates");
        m.put("نماذج لكشكول التحضير للطباعة", "Printable prep-notebook templates");
        m.put("نوفمبر", "November");
        m.put("توقيت الحصص", "Lesson times");
        m.put("٣ أرقام بس، والباقي يتحسب لوحده.", "Three numbers only, the rest is calculated.");
        m.put("بداية اليوم", "Day start");
        m.put("مدة الحصة", "Lesson length");
        m.put("استراحة قصيرة بين الحصص", "Short break between lessons");
        m.put("الفسحة الكبيرة بعد الحصة التالتة", "Long break after the third lesson");
        m.put("كمّل الحصص السبع", "Fill all seven lessons");
        m.put("استخدم الافتراضي الجاهز", "Use the ready default");
        m.put("دقيقة", "min");
        m.put("دقايق", "mins");
        m.put("مش مظبوطة", "Not set");
        m.put("الجدول", "Table");
        m.put("عرض الجدول", "View table");
        m.put("تفريغ الخانات دفعة واحدة", "Clear all cells");
        m.put("حفظ", "Save");
        m.put("اعتبارًا من", "Effective from");
        m.put("النسخ السابقة", "Previous versions");
        m.put("مفعّل", "On");
        m.put("متوقف", "Off");
        m.put("مش مظبوطة", "Not set");
        m.put("مفيش نسخ سابقة لسه", "No previous versions yet");
        m.put(" (الأحدث)", " (latest)");
        m.put("هتتفتح في المرحلة الجاية", "Coming in the next stage");
        m.put("هنضيف الإذاعة أول ما نجهزها", "We will add it as soon as it is ready");
        m.put("هنضيفه أول ما نجهزه", "We will add it as soon as it is ready");
        m.put("هنضيفها أول ما نجهزها", "We will add it as soon as it is ready");
        m.put("هيتم ربط «تليجرام» في النسخة النهائية", "Telegram will be connected in the final version");
        m.put("هيتم ربط «ماسنجر» في النسخة النهائية", "Messenger will be connected in the final version");
        m.put("واتساب", "WhatsApp");
        m.put("وضع القراءة", "Reading mode");
        m.put("يناير", "January");
        m.put("يوليو", "July");
        m.put("يونيو", "June");
        m.put("٢٠٢٦/٢٠٢٧ · ١٥٤ صفحة · قارئ داخلي", "2026/2027 · 154 pages · built-in reader");
        m.put("٢٠٢٦/٢٠٢٧ · ٧٤ صفحة · قارئ داخلي", "2026/2027 · 74 pages · built-in reader");
        m.put("٥ أيام — الأحد للخميس", "5 days — Sunday to Thursday");
        m.put("٦ أيام — السبت للخميس", "6 days — Saturday to Thursday");
        m.put("٪", "%");
        m.put("أيام العمل", "Working days");
        m.put("٥ أيام — الأحد للخميس", "5 days — Sunday to Thursday");
        m.put("٦ أيام — السبت للخميس", "6 days — Saturday to Thursday");
        m.put("فاضي", "Empty");
        m.put("مسح الحصة", "Clear the period");
        m.put("مفيش حصص النهاردة", "No lessons today");
        m.put("فصولك", "My classes");
        m.put("ضيف فصل", "Add class");
        m.put("تعديل", "Edit");
        m.put("حذف", "Delete");
        m.put("اختيار الفصل", "Select the class");
        m.put("مفيش فصول محفوظة", "No saved classes");
        m.put("ضيف فصولك الأول", "Add your classes first");
        m.put("اتختار الفصل", "Class selected");
        m.put("اتحذف الفصل", "Class deleted");
        m.put("تعديل الفصل", "Edit the class");
        m.put("هيتم ربط «تليجرام» في النسخة النهائية", "Telegram will be connected in the final version");
        m.put("هيتم ربط «ماسنجر» في النسخة النهائية", "Messenger will be connected in the final version");
        m.put("المادة", "Subject");
        m.put("الصف", "Grade");
        m.put("الترم", "Term");
        m.put("الاسم", "Name");
        m.put("هتحذف الفصل ده من فصولك؟", "Remove this class from your classes?");
        m.put("إلغاء", "Cancel");
        m.put("اختر فصولك", "Pick your classes");
        m.put("لسه مختارش فصولك", "No classes yet");
        m.put("الترم الأول", "Term 1");
        m.put("الترم الثاني", "Term 2");
        m.put("أقسام المادة", "Subject sections");
        m.put("توزيعة الوزارة وتوزيعة المرشد", "Ministry plan and Morshed plan");
        m.put("التحضير اليومي ونماذج الدفتر", "Daily preparation and notebook templates");
        m.put("أداءات الأسبوع وحلولها", "The week's performance and its solutions");
        m.put("تقييم الأسبوع وحلوله", "The week's test and its solutions");
        m.put("الدرجات والمواظبة", "Grades & attendance");
        m.put("العام الدراسي ٢٠٢٦ / ٢٠٢٧", "School year 2026 / 2027");
        m.put("دعوة صديق", "Invite a friend");
        m.put("عربي", "Arabic");
        m.put("إنجليزي", "English");
        m.put("رياضيات", "Math");
        m.put("دراسات", "Social studies");
        m.put("علوم", "Science");
        m.put("دين", "Religion");
        m.put("فنية", "Art");
        m.put("تكنولوجيا", "ICT");
        m.put("مجالات", "Activities");
        m.put("موسيقية", "Music");
        m.put("بدنية", "PE");
        m.put("توكاتسو", "Tokkatsu");
        m.put("املأ جدولك", "Fill your timetable");
        m.put("الحصة / اليوم", "Period / Day");
        m.put("تنبيه الحصص", "Lesson alerts");
        m.put("مواعيد الحصص", "Lesson times");
        m.put("هنضيفها قريب", "Coming soon");
        m.put("شغال", "On");
        m.put("مقفول", "Off");
        M = m;
        return m;
    }

    public static boolean on(Context c) {
        return Prefs.langOn(c);
    }

    /** نص حسب اللغة الحالية */
    public static String t(Context c, String ar) {
        return on(c) ? tr(ar) : ar;
    }

    private static final String[][] PREFIX = {
            {"الحصة ", "Period "},
            {"الصف ", "Grade "},
            {"الترم ", "Term "},
            {"ملزمة الترم ", "Term booklet "},
            {"المرحلة ", "Stage "}
    };

    public static String tr(String s) {
        if (s == null || s.length() == 0) return s;
        String e = map().get(s);
        if (e != null) return e;
        for (int i = 0; i < PREFIX.length; i++) {
            if (s.startsWith(PREFIX[i][0])) {
                String rest = s.substring(PREFIX[i][0].length());
                String re = map().get(rest);
                return PREFIX[i][1] + (re != null ? re : rest);
            }
        }
        return s;
    }

    /** ٠١٢٣٤٥٦٧٨٩ ← 0123456789 */
    public static String digits(String s) {
        if (s == null) return s;
        StringBuilder sb = null;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '\u0660' && ch <= '\u0669') {
                if (sb == null) sb = new StringBuilder(s);
                sb.setCharAt(i, (char) ('0' + (ch - '\u0660')));
            }
        }
        return sb == null ? s : sb.toString();
    }

    /** يترجم كل النصوص الظاهرة في الشاشة (أو يرجعها عربي) */
    public static void apply(View v, Context c) {
        if (v == null) return;
        boolean en = on(c);
        walk(v, en);
    }

    private static void walk(View v, boolean en) {
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            CharSequence cs = t.getText();
            String cur = cs == null ? "" : cs.toString();
            Object tag = t.getTag(R.id.mr_ar);
            String base;
            if (tag instanceof String) {
                String b = (String) tag;
                if (cur.equals(b) || cur.equals(out(b, en))) base = b;
                else base = cur;
            } else {
                base = cur;
            }
            t.setTag(R.id.mr_ar, base);
            String want = out(base, en);
            if (!want.equals(cur)) t.setText(want);
            if (v instanceof EditText) {
                CharSequence h = ((EditText) v).getHint();
                if (h != null) {
                    String hs = h.toString();
                    Object htag = t.getTag(R.id.mr_arh);
                    String hb;
                    if (htag instanceof String && (hs.equals(htag) || hs.equals(out((String) htag, en)))) hb = (String) htag;
                    else hb = hs;
                    t.setTag(R.id.mr_arh, hb);
                    String hw = out(hb, en);
                    if (!hw.equals(hs)) ((EditText) v).setHint(hw);
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) walk(g.getChildAt(i), en);
        }
    }

    private static String out(String base, boolean en) {
        if (base == null) return "";
        if (!en) return base;
        return digits(tr(base));
    }
}
