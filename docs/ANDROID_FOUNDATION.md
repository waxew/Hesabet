# زیرساخت Android — وضعیت نسخه 0.2.0

## وضعیت
- شاخه توسعه: feat/ledger-dashboard
- شناسه برنامه: com.waxew.hesabet (موقت تا پیش از اولین انتشار عمومی)
- نسخه در حال توسعه: 0.2.0
- حداقل Android: 11 / API 30
- Compile/Target SDK: 36
- JVM: 17

## فناوری
- Kotlin 2.2.21
- Android Gradle Plugin 8.13.2
- Gradle Wrapper 8.13
- Jetpack Compose و Material 3
- Room 2.8.3
- MVVM و Repository
- Kotlin Coroutines و Flow
- JUnit 4
- GitHub Actions

## مدل محلی
- هر نصب یک LocalProfile دارد.
- یک پروفایل می‌تواند چند دفتر مستقل بسازد.
- هر دفتر دارای نام، نوع، واحد پول پایه و زمان ایجاد/ویرایش است.
- حساب‌های پایه هر دفتر به‌صورت خودکار و تکرارناپذیر ایجاد می‌شوند.
- داده‌ها در فضای خصوصی برنامه ذخیره می‌شوند.

## دفترکل نسخه ۲
- Account: حساب با کد، نوع و ماهیت بدهکار/بستانکار.
- JournalEntry: سند مالی شامل عنوان، نوع، مبلغ و زمان.
- JournalLine: ردیف بدهکار یا بستانکار سند.
- دریافت، پرداخت، انتقال و موجودی اولیه با سند دوطرفه ثبت می‌شوند.
- ثبت سند و ردیف‌ها اتمیک است.
- مبلغ به‌صورت Long ذخیره می‌شود؛ Float/Double برای پول استفاده نمی‌شود.
- Migration از دیتابیس نسخه ۱ به ۲ اضافه شده است.

## حریم خصوصی
- برنامه در Foundation مجوز INTERNET ندارد.
- Android Auto Backup غیرفعال است.
- دیتابیس در فضای خصوصی برنامه قرار دارد.
- قفل PIN، زیست‌سنجی و Backup/Restore دستی هنوز در برنامه پیاده‌سازی نشده‌اند.

## دستورات
- ./gradlew :app:assembleDebug
- ./gradlew :app:testDebugUnitTest
- ./gradlew :app:lintDebug

خروجی APK: app/build/outputs/apk/debug/app-debug.apk

## CI
Run 46405910934 برای Commit رابط جدید موفق شد:
- Lint: موفق
- Unit Tests: موفق
- assembleDebug: موفق
- Artifact: hesabet-debug-apk

## موارد باقی‌مانده
- قفل PIN، BiometricPrompt و سیاست تلاش ناموفق.
- تنظیم زمان قفل و مخفی‌سازی مبالغ.
- Backup/Restore محلی با اعتبارسنجی و نسخه‌بندی.
- تست نصب روی Android 11 و بررسی گوشی/تبلت واقعی.
- تکمیل تست‌های Migration و دیتابیس.
