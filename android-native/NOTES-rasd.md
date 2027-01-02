# تحويل «سجلات الرصد» لأندرويد أصلي — خطة التنفيذ

المصدر: https://morshed-rasd.surge.sh/rasd.html (١٢٥ كيلو). الشاشة الحالية WebView في RasdActivity.

## نموذج البيانات (نفس مفاتيح ١٢٩٩ — لازم تتطابق حرفيًا)
localStorage:
- `rasd_v1` = JSON:
  { v:1,
    classes:[{ id:'c1', name:'', students:[] }],
    cur:'c1',
    marks:{ [classId]: { [week]: { [studentId]: mark } } },
    exams:{ ... },
    dates:{ ... },
    att:{ ... },
    ui:{ tab:'att', week:0, month:0, attMode, curRow, day, mute } }
- `rasd_ndays` = '5' | '6' (أيام العمل)
- `rasd_live` = '4' (افتراضي) — عدّاد الرصد الحيّ
- `rasd_lock` = '8' (افتراضي) — قفل التعديل
- `mr_cls` = [{s,g,c}] (نفس فصولنا)

## الوظائف في rasd.html (مفاتيح التنفيذ)
absDay, absDays, actualDays, attAll, attWeek, backup, blank, buildPrintForm, cdAvg, cdOf,
cleanNames, cleanOneColumn, clearAll, clearCell, cls, clsLabel, clsWords, commit,
confirmEditDay, curWeekIdx, dISO, dateBar, …

## خطة الجلسات
1. تخزين: `RasdStore.java` بيقرا/يكتب نفس JSON في SharedPreferences باسم مطابق + migration من mr_cls.
2. الشاشة: هيدر 76dp + تبويبات (رصد/امتحانات/غياب) + شبكة الطلاب × الأسابيع بنفس ألوان 1299.
3. وضع التعديل: إدخال درجة لكل طالب/أسبوع، العدّاد rasd_live، القفل rasd_lock، حفظ/تفريغ.
4. الطباعة/الصورة: نفس فكرة drawSnap للجدول (Bitmap من الكود).
5. حذف RasdActivity القديم + أي WebView، وتحديث المزيد/الرئيسية.

## مرجع الشكل
صور 1299: /downloads/c03-rasd-ad4aef4c.png (مقارنة)، وصور tt-* للجدول كمرجع أسلوب.
