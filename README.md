# Hesabet | حسابِت

اپلیکیشن خصوصی مدیریت مالی و حسابداری برای یک کاربر؛ فارسی، راست‌چین، آفلاین و چنددفتره.

## وضعیت توسعه

- نسخه در حال توسعه: 0.3.0
- شاخه فعال: feat/parties-ledger
- حداقل Android: 11 / API 30
- دستگاه‌های هدف: گوشی و تبلت
- MVP هدف: نسخه 0.3.0

## مدل استفاده

هر نصب برنامه برای یک نفر است و فقط صاحب آن به اطلاعات دسترسی دارد. کاربر می‌تواند چند دفتر مستقل با نوع انتخابی بسازد؛ مانند شخصی، خانوادگی، مغازه یا کسب‌وکار. نقش، عضو، دعوت، دفتر مشترک یا اشتراک‌گذاری اطلاعات وجود ندارد.

استفاده محلی بدون اینترنت و ثبت‌نام اجباری است. حساب آنلاین و Sync شخصی فقط در صورت تصویب و برای دستگاه‌های متعلق به همان کاربر در نسخه‌های بعدی بررسی می‌شوند.

## قابلیت‌های موجود در شاخه توسعه

- ساخت و انتخاب چند دفتر مالی مستقل.
- ایجاد خودکار حساب‌های پایه هر دفتر: صندوق، بانک، کیف پول، سرمایه اولیه، درآمد و هزینه.
- ثبت دریافت، پرداخت، انتقال و موجودی اولیه با سند دوطرفه.
- کنترل توازن بدهکار/بستانکار و ثبت اتمیک سند.
- داشبورد مالی، صفحات حساب‌ها، تراکنش‌ها و دفترها.
- مدیریت طرف‌حساب: شخص حقیقی/حقوقی، نقش‌ها، اطلاعات تماس و یادداشت.
- جستجو، ایجاد، ویرایش و بایگانی نرم طرف‌حساب.
- پرونده مالی با خلاصه دریافت/پرداخت و گردش‌های مرتبط.
- اتصال اختیاری طرف‌حساب به اسناد دریافت و پرداخت.
- Migration پایگاه داده از Room نسخه ۲ به ۳.

قابلیت‌های نسخه 0.3.0 در شاخه توسعه هستند؛ تا زمان موفقیت CI و انتشار نسخه، وضعیت آن‌ها را در docs/FEATURE_STATUS.md بررسی کنید.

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

## CI

Workflow در .github/workflows/android.yml روی Push و Pull Request اجرا می‌شود. پس از موفقیت Lint، تست واحد و Build، APK آزمایشی به‌صورت Artifact بارگذاری می‌شود.

آخرین CI موفق دفترکل و داشبورد:
https://github.com/waxew/Hesabet/actions/runs/46405910934

## مستندات

- docs/PROJECT_BRIEF.md
- docs/PROJECT_BLUEPRINT.md
- docs/ANDROID_FOUNDATION.md
- docs/LEDGER_DASHBOARD_MILESTONE.md
- docs/DATABASE_SCHEMA.md
- docs/ACCOUNTING_RULES.md
- docs/FEATURE_STATUS.md
- docs/FEATURE_DEPENDENCIES.md
- docs/DEVELOPMENT_ROADMAP.md
- docs/HANDOFF.md

## حریم خصوصی

برنامه در Foundation مجوز اینترنت ندارد و Android Auto Backup غیرفعال است. Backup دستی و رمزگذاری‌شده باید پیش از استفاده عملیاتی از داده‌های مهم مالی تکمیل شود. هیچ کلید امضا، رمز، Token یا داده واقعی مالی را در مخزن قرار ندهید.
