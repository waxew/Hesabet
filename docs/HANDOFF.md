# نقطه تحویل و ادامه پروژه

آخرین به‌روزرسانی: 2026-11-30

## وضعیت فعلی
- مخزن: waxew/Hesabet
- شاخه فعال: feat/android-foundation
- مرحله: نسخه 0.1.0 — Android Foundation
- Blueprint و محدوده MVP نسخه 0.3.0 تأیید شده‌اند.
- Mother Template بررسی شده؛ این قالب شامل قواعد و مستندات است و سورس آماده Android ندارد.
- سورس اولیه Android و پیکربندی CI در شاخه توسعه ایجاد شده‌اند.
- اجرای دوم GitHub Actions با شناسه 46402344644 در تاریخ 2026-11-30 با نتیجه success پایان یافت.
- مراحل Android SDK، Gradle، Lint، Unit Tests، assembleDebug و بارگذاری Artifact همگی موفق شدند.
- Artifact با نام hesabet-debug-apk و حجم 10,236,428 بایت تولید شده است؛ انقضا: 2026-12-14.
- این نتیجه موفقیت CI را تأیید می‌کند، اما هنوز جایگزین تست نصب و اجرای دستی روی گوشی و تبلت نیست.

## تصمیمات قطعی محصول
- Hesabet خصوصی و تک‌کاربره است؛ هر نصب برای یک نفر.
- فقط صاحب برنامه به اطلاعات دسترسی دارد.
- هر نصب یک پروفایل محلی دارد و می‌تواند چند دفتر مستقل بسازد.
- نوع دفتر هنگام ساخت انتخاب می‌شود.
- هیچ نقش، عضو، دعوت، دفتر مشترک، اشتراک‌گذاری یا دسترسی کاربر دیگری وجود ندارد.
- استفاده محلی و آفلاین بدون ثبت‌نام اجباری است.
- حداقل Android 11 / API 30؛ گوشی و تبلت با رابط تطبیقی.
- ایران، فارسی، RTL و تقویم شمسی.
- حسابداری دوطرفه در دامنه هدف.
- قفل محلی: PIN چهار تا شش رقمی، زیست‌سنجی، مخفی‌سازی مبلغ و زمان ۱، ۵، ۱۰، ۱۵ یا ۳۰ دقیقه؛ «هرگز» با تأیید و هشدار.
- حساب آنلاین/Passkey و Sync فقط برای Backup/Sync شخصی آینده؛ OTP فعلاً زیرساخت ندارد و موکول است.
- Stack تأییدشده: Kotlin، Jetpack Compose، Room، MVVM/Repository، Gradle Kotlin DSL، JDK 17 و GitHub Actions.
- مستندات و کامنت‌های توضیحی فارسی؛ شناسه‌های فنی انگلیسی.

## تغییرات Foundation
- پروژه Android با package موقت com.waxew.hesabet
- minSdk برابر 30 و compile/target SDK برابر 36
- Gradle Wrapper 8.13 و AGP 8.13.2
- Kotlin 2.2.21 و Compose
- مدل اولیه LocalProfile و Book در Room
- Repository و ViewModel برای ساخت/فهرست دفترها
- صفحه فارسی RTL با چیدمان تک‌ستونه و تطبیقی برای صفحه عریض
- تست واحد اعتبارسنجی نام دفتر
- GitHub Actions برای lintDebug، testDebugUnitTest و assembleDebug

## نتیجه CI نسخه Foundation
- Run: https://github.com/waxew/Hesabet/actions/runs/46402344644
- Commit: 27765cdc3be10f65e968078ce0d3d2b5dd082c4e
- نتیجه: success
- Artifact: hesabet-debug-apk
- SHA-256: d8d4e79df4f4c1a142adca33102484bca07dd262e714966a5dfed3bd681a94bc

## موارد باقی‌مانده نسخه 0.1.0
1. دریافت نتیجه اولین CI و رفع خطاهای احتمالی.
2. قفل PIN، زیست‌سنجی و سیاست تلاش ناموفق.
3. تنظیم زمان قفل و مخفی‌سازی مبالغ.
4. Backup/Restore محلی با اعتبارسنجی و نسخه‌بندی.
5. تست واقعی روی Android 11 و گوشی/تبلت.
6. تولید و بازبینی Room Schema و Migration.

## گام بعدی
دانلود APK آزمایشی از Artifact اجرای موفق CI و نصب/اجرای آن روی Android 11 به بالا؛ سپس تکمیل PIN، زیست‌سنجی و Backup/Restore.
