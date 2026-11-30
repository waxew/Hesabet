# گزارش تغییرات مستندات و کارهای انجام‌شده

## 2026-11-30 — ایجاد پایه مستندات Hesabet
- ثبت مستندات محصول، معماری، حسابداری، امنیت، تست و نسخه‌بندی.
- افزودن قواعد مشارکت، Issue و Pull Request.

## 2026-11-30 — تأیید Blueprint و آغاز Android Foundation
- کاربر Blueprint، Stack پیشنهادی و MVP نسخه 0.3.0 را تأیید کرد.
- شاخه feat/android-foundation برای توسعه ایجاد شد.
- پروژه Native Android با Kotlin، Jetpack Compose و Room پایه‌گذاری شد.
- Gradle Wrapper، Version Catalog، تنظیمات minSdk=30 و GitHub Actions اضافه شدند.
- مدل اولیه LocalProfile و Book، DAO، Repository و ViewModel اضافه شدند.
- صفحه اولیه فارسی RTL برای ساخت و فهرست دفترها و چیدمان تطبیقی اضافه شد.
- تست واحد اعتبارسنجی نام دفتر اضافه شد.
- نتیجه Build و CI باید از اجرای GitHub Actions دریافت شود؛ تا پیش از آن، موفقیت Build ادعا نمی‌شود.


## 2026-11-30 — موفقیت اولین Build و CI
- خطای نصب بسته منسوخ SDK با حذف درخواست نصب `tools` اصلاح شد.
- اجرای GitHub Actions با شناسه 46402344644 موفق شد.
- Lint، تست‌های واحد و assembleDebug همگی موفق شدند.
- Artifact با نام hesabet-debug-apk تولید شد؛ حجم 10,236,428 بایت و اعتبار تا 2026-12-14.
- تست نصب و اجرای دستی APK روی دستگاه Android 11 به بالا همچنان باقی است.
