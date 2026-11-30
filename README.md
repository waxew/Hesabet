# Hesabet | حسابِت

اپلیکیشن خصوصی مدیریت مالی و حسابداری برای یک کاربر؛ فارسی، راست‌چین، آفلاین و چنددفتره.

## وضعیت توسعه

- نسخه آزمایشی فعلی: 0.4.0
- شاخه توسعه: feat/financial-reports
- حداقل Android: 11 / API 30
- دستگاه‌های هدف: گوشی و تبلت
- CI نسخه 0.4.0: موفق
- تست نصب واقعی: هنوز نیازمند آزمون روی دستگاه

## مدل استفاده

هر نصب برنامه برای یک نفر است و فقط صاحب آن به اطلاعات دسترسی دارد. کاربر می‌تواند چند دفتر مستقل با نوع انتخابی بسازد؛ مانند شخصی، خانوادگی، مغازه یا کسب‌وکار. نقش، عضو، دعوت، دفتر مشترک یا اشتراک‌گذاری اطلاعات وجود ندارد.

استفاده محلی و آفلاین بدون ثبت‌نام اجباری است. حساب آنلاین و Sync شخصی فقط در صورت تصویب و برای دستگاه‌های متعلق به همان کاربر در نسخه‌های بعدی بررسی می‌شوند.

## قابلیت‌های پیاده‌سازی‌شده در شاخه فعلی

- ساخت و انتخاب چند دفتر مالی مستقل.
- حساب‌های پایه هر دفتر: صندوق، بانک، کیف پول، سرمایه اولیه، درآمد، هزینه، مطالبات و بدهی.
- ثبت دریافت، پرداخت، انتقال و موجودی اولیه با سند دوطرفه.
- کنترل توازن بدهکار/بستانکار و ثبت اتمیک سند.
- داشبورد مالی، صفحات حساب‌ها، تراکنش‌ها و دفترها.
- مدیریت طرف‌حساب: شخص حقیقی/حقوقی، نقش‌ها، اطلاعات تماس و یادداشت.
- پرونده مالی و اتصال طرف‌حساب به دریافت/پرداخت.
- ثبت طلب و بدهی با سررسید اختیاری.
- تسویه کامل و جزئی از صندوق، بانک یا کیف پول.
- گزارش تراز آزمایشی تا تاریخ پایان انتخابی.
- گزارش درآمد و هزینه در بازه زمانی انتخابی.
- گردش حساب با مانده ابتدای دوره و مانده جاری.
- فیلتر تاریخ و طرف‌حساب.
- خروجی PDF و CSV قابل بازشدن در Excel.

این نسخه هنوز Release پایدار نیست. قفل برنامه، Backup/Restore رمزگذاری‌شده، کدینگ قابل ویرایش، تست نصب واقعی و بررسی خروجی PDF روی دستگاه از کارهای باقی‌مانده‌اند.

## فناوری

- Kotlin 2.2.21
- Jetpack Compose و Material 3
- Android Gradle Plugin 8.13.2
- Gradle Wrapper 8.13
- Room 2.8.3
- MVVM + Repository
- Coroutines / Flow
- JUnit
- GitHub Actions

## ساخت APK آزمایشی

نیازمندی‌ها: JDK 17 و Android SDK 36.

Linux/macOS: ./gradlew :app:assembleDebug

Windows: gradlew.bat :app:assembleDebug

مسیر خروجی: app/build/outputs/apk/debug/app-debug.apk

## اجرای تست و Lint

- ./gradlew :app:testDebugUnitTest
- ./gradlew :app:lintDebug

## CI نسخه 0.4.0

Run 46421671740 موفق است:
https://github.com/waxew/Hesabet/actions/runs/46421671740

Lint، Unit Tests، assembleDebug و بارگذاری Artifact موفق شدند. Artifact آزمایشی با نام hesabet-debug-apk تا 2026-12-14 در GitHub Actions نگهداری می‌شود.

## مستندات

- docs/PROJECT_BRIEF.md
- docs/PROJECT_BLUEPRINT.md
- docs/ANDROID_FOUNDATION.md
- docs/LEDGER_DASHBOARD_MILESTONE.md
- docs/PARTY_MILESTONE.md
- docs/OBLIGATIONS_MILESTONE.md
- docs/REPORTS_MILESTONE.md
- docs/DATABASE_SCHEMA.md
- docs/ACCOUNTING_RULES.md
- docs/FEATURE_STATUS.md
- docs/FEATURE_DEPENDENCIES.md
- docs/DEVELOPMENT_ROADMAP.md
- docs/HANDOFF.md

## حریم خصوصی

برنامه در Foundation مجوز اینترنت ندارد و Android Auto Backup غیرفعال است. Backup دستی و رمزگذاری‌شده باید پیش از استفاده عملیاتی از داده‌های مهم مالی تکمیل شود. هیچ کلید امضا، رمز، Token یا داده واقعی مالی را در مخزن قرار ندهید.
