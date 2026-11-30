# زیرساخت Android — وضعیت نسخه 0.3.0

## وضعیت
- شاخه توسعه: feat/parties-ledger
- شناسه برنامه: com.waxew.hesabet (موقت تا پیش از اولین انتشار عمومی)
- نسخه در حال توسعه: 0.3.0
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
- هر دفتر دارای نام، نوع و واحد پول پایه است.
- حساب‌های پایه هر دفتر به‌صورت خودکار و تکرارناپذیر ایجاد می‌شوند.
- داده‌ها در فضای خصوصی برنامه ذخیره می‌شوند.

## دفترکل نسخه ۲
- Account: حساب با کد، نوع و ماهیت بدهکار/بستانکار.
- JournalEntry: سند مالی شامل عنوان، نوع، مبلغ و زمان.
- JournalLine: ردیف بدهکار یا بستانکار سند.
- دریافت، پرداخت، انتقال و موجودی اولیه با سند دوطرفه ثبت می‌شوند.
- ثبت سند و ردیف‌ها اتمیک است.
- مبلغ به‌صورت Long ذخیره می‌شود؛ Float/Double برای پول استفاده نمی‌شود.

## طرف‌حساب نسخه ۳
- Party و PartyRole: مشخصات شخص/شرکت و نقش‌های مرتبط.
- PartyRepository و PartyDao: ایجاد، ویرایش، بایگانی، جستجو و گردش مرتبط.
- JournalEntryParty: اتصال اختیاری سند دریافت/پرداخت به یک طرف‌حساب.
- انتقال و موجودی اولیه در نسخه فعلی طرف‌حساب نمی‌پذیرند.
- Migration از Room نسخه ۲ به ۳ داده‌های قبلی را حفظ می‌کند.

## حریم خصوصی
- استفاده محلی بدون ثبت‌نام و بدون اینترنت اجباری است.
- Android Auto Backup غیرفعال است.
- دیتابیس در فضای خصوصی برنامه قرار دارد.
- قفل PIN، زیست‌سنجی و Backup/Restore دستی هنوز تکمیل نشده‌اند.

## دستورات
- ./gradlew :app:assembleDebug
- ./gradlew :app:testDebugUnitTest
- ./gradlew :app:lintDebug

خروجی APK:
app/build/outputs/apk/debug/app-debug.apk

## CI
- CI دفترکل و داشبورد در Run 46405910934 موفق شد.
- CI شاخه feat/parties-ledger باید پس از آخرین Commit بررسی شود.

## موارد باقی‌مانده
- تأیید CI نسخه 0.3.0 و تست نصب واقعی.
- تکمیل بدهی، طلب و تسویه جزئی.
- تکمیل کدینگ قابل ویرایش و دوره مالی.
- قفل PIN، BiometricPrompt و Backup/Restore.
