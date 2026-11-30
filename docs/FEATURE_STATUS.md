# وضعیت قابلیت‌ها

> وضعیت واقعی کد با نیازمندی تأییدشده متفاوت است؛ «In progress» به معنی آماده بودن برای انتشار نیست.

| قابلیت | نسخه | اولویت | وضعیت | وابستگی |
|---|---|---|---|---|
| ساختار Native Android و Gradle Wrapper | 0.1.0 | P0 | Tested (CI) | JDK 17 و AGP |
| GitHub Actions برای Lint، تست و APK | 0.1.0 | P0 | Tested — موفق در Run 46402344644 | Gradle Wrapper و Android SDK |
| LocalProfile یکتا برای هر نصب | 0.1.0 | P0 | In progress | Room |
| ساخت و فهرست دفترهای محلی | 0.1.0 | P0 | In progress | LocalProfile، Book و Repository |
| انتخاب نوع دفتر هنگام ساخت | 0.1.0 | P0 | In progress — Build موفق؛ تست دستی باقی است | BookType |
| رابط فارسی و RTL | 0.1.0 | P0 | In progress | Compose |
| چیدمان تطبیقی گوشی و تبلت | 0.1.0 | P0 | In progress | Compose و عرض صفحه |
| قفل PIN و زیست‌سنجی | 0.1.0 | P0 | Planned | Android Keystore و BiometricPrompt |
| تنظیم زمان قفل و مخفی‌سازی مبالغ | 0.1.0 | P0 | Planned | امنیت محلی و تنظیمات |
| Backup/Restore محلی | 0.1.0 | P0 | Planned | Room، فایل نسخه‌دار و اعتبارسنجی |
| کدینگ و موتور سند دوطرفه | 0.2.0 | P0 | Planned | Chart of Accounts |
| دوره مالی و تراز آزمایشی | 0.2.0 | P0 | Planned | Ledger |
| حساب‌ها و صندوق | 0.3.0 | P0 | Planned | Ledger |
| طرف‌حساب | 0.3.0 | P0 | Planned | Book |
| درآمد، هزینه و انتقال | 0.3.0 | P0 | Planned | Financial Accounts و Ledger |
| بدهی، طلب و تسویه جزئی | 0.3.0 | P0 | Planned | Party و Ledger |
| داشبورد و گزارش پایه | 0.3.0 | P0 | Planned | Ledger و Transactions |
| چک و راس‌گیری | 0.4.0 | P1 | Planned | Accounts و Parties |
| تقویم و یادآور | 0.4.0 | P1 | Planned | Dates و WorkManager |
| وام و اقساط | 0.5.0 | P1 | Planned | Ledger و Reminder |
| خرید، فروش و فاکتور | 0.5.0 | P1 | Planned | Party و Accounts |
| کالا و انبار | 0.6.0 | P2 | Planned | Invoice و Inventory |
| پروژه و بودجه | 0.6.0 | P2 | Planned | Transactions |
| گزارش پیشرفته و اهداف | 0.7.0 | P2 | Planned | Ledger و Reports |
| OCR و ثبت سریع | 0.8.0 | P2 | Planned | Files و Review |
| دستیار هوشمند و ویجت | 0.8.0 | P2 | Planned | Data و Android |
| حساب آنلاین و Sync شخصی | 0.9.0 یا بعدتر | P2 | Deferred | Backend و Passkey |
| OTP پیامکی/ایمیلی | نامشخص | P2 | Deferred | تصمیم مستقل و زیرساخت ارسال؛ فعلاً وجود ندارد |

## نتیجه CI
- آخرین CI: موفق (2026-11-30)، Run ID: 46402344644.
- Lint، Unit Tests و assembleDebug موفق شدند.
- Artifact آزمایشی hesabet-debug-apk تولید و بارگذاری شد.
- تست نصب واقعی روی دستگاه Android 11 و آزمون رابط گوشی/تبلت هنوز انجام نشده است.

## قواعد وضعیت
- In progress: کد در شاخه توسعه ثبت شده اما معیار پذیرش کامل نیست.
- Implemented: کد قابلیت کامل شده است.
- Tested: تست واقعی موفق اجرا شده است.
- Released: Tag/Release منتشر شده است.
