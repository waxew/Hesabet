# زیرساخت Android — نسخه 0.1.0

## وضعیت
- شاخه: feat/android-foundation
- شناسه برنامه: com.waxew.hesabet (موقت تا پیش از اولین انتشار عمومی)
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
- شناسه پروفایل با UUID تولید می‌شود.
- هر پروفایل چند دفتر مستقل می‌سازد.
- دفتر دارای نام، نوع، واحد پول پایه و زمان ایجاد/ویرایش است.
- دفتر به پروفایل همان نصب متصل است.
- بایگانی با isArchived انجام می‌شود.

## حریم خصوصی
- برنامه در Foundation مجوز INTERNET ندارد.
- Android Auto Backup غیرفعال است.
- دیتابیس در فضای خصوصی برنامه قرار دارد.
- قفل PIN، زیست‌سنجی و Backup/Restore دستی در ادامه Milestone 0.1.0 تکمیل می‌شوند.

## دستورات
- ./gradlew :app:assembleDebug
- ./gradlew :app:testDebugUnitTest
- ./gradlew :app:lintDebug

خروجی APK: app/build/outputs/apk/debug/app-debug.apk

## CI
Workflow در .github/workflows/android.yml، Lint، تست واحد و assembleDebug را اجرا می‌کند و APK را فقط پس از موفقیت به‌صورت Artifact بارگذاری می‌کند.

## موارد باقی‌مانده
- قفل PIN، BiometricPrompt و سیاست تلاش ناموفق
- زمان قفل و مخفی‌سازی مبالغ
- Backup/Restore محلی
- تست Android 11 و گوشی/تبلت
- Room Schema و Migration
