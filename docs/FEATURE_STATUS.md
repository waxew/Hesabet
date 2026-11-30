# وضعیت قابلیت‌ها

> وضعیت واقعی کد با نیازمندی تأییدشده متفاوت است؛ ساخت APK به‌تنهایی به معنی تکمیل و انتشار محصول نیست.

| قابلیت | نسخه | اولویت | وضعیت | وابستگی |
|---|---|---|---|---|
| ساختار Native Android و Gradle Wrapper | 0.1.0 | P0 | Tested (CI پایه) | JDK 17 و AGP |
| GitHub Actions برای Lint، تست و APK | 0.1.0 | P0 | Tested (CI پایه) | Gradle Wrapper و Android SDK |
| LocalProfile یکتا برای هر نصب | 0.1.0 | P0 | In progress | Room |
| ساخت و فهرست دفترهای محلی | 0.1.0 | P0 | In progress | LocalProfile، Book و Repository |
| انتخاب نوع دفتر هنگام ساخت | 0.1.0 | P0 | In progress | BookType |
| رابط فارسی و RTL | 0.1.0 | P0 | In progress | Compose |
| چیدمان تطبیقی گوشی و تبلت | 0.1.0 | P0 | In progress؛ آزمون دستگاه باقی است | Compose |
| قفل PIN و زیست‌سنجی | 0.1.0 | P0 | Planned | Android Keystore و BiometricPrompt |
| تنظیم زمان قفل و مخفی‌سازی مبالغ | 0.1.0 | P0 | Planned | امنیت محلی و تنظیمات |
| Backup/Restore محلی | 0.1.0 | P0 | Planned | Room، فایل نسخه‌دار و اعتبارسنجی |
| حساب‌های پایه و مانده‌گیری | 0.2.0 | P0 | Tested (CI) | Account و JournalLine |
| ثبت دریافت، پرداخت و انتقال | 0.2.0 | P0 | Tested (CI) | LedgerRepository |
| ثبت موجودی اولیه | 0.2.0 | P0 | Tested (CI) | حساب سرمایه اولیه |
| سند دوطرفه و کنترل توازن | 0.2.0 | P0 | Tested (CI) | JournalEntry و JournalLine |
| داشبورد جدید و ناوبری اصلی | 0.2.0 | P0 | Tested (CI) | Book و Ledger State |
| صفحه حساب‌ها و گردش پایه | 0.2.0 | P0 | Tested (CI) | AccountDao |
| فیلتر فهرست تراکنش‌ها | 0.2.0 | P1 | Tested (CI) | JournalEntryDao |
| کدینگ قابل ویرایش و دوره مالی | 0.3.0 | P0 | Planned | Chart of Accounts و FiscalPeriod |
| طرف‌حساب | 0.3.0 | P0 | Planned | Book |
| بدهی، طلب و تسویه جزئی | 0.3.0 | P0 | Planned | Party و Ledger |
| گزارش پایه و تراز آزمایشی | 0.3.0 | P0 | Planned | Ledger |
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

- CI پایه Foundation در Run 46402344644 موفق بوده است.
- CI تغییرات دفترکل و رابط جدید در Run 46405910934 با نتیجه success پایان یافت.
- Lint، Unit Tests و assembleDebug موفق شدند و Artifact آزمایشی تولید شد.
- تست نصب واقعی و بررسی رابط روی گوشی/تبلت هنوز انجام نشده است.
- تست نصب واقعی روی Android 11 و آزمون گوشی/تبلت هنوز انجام نشده است.

## قواعد وضعیت

- In progress: کد در شاخه توسعه ثبت شده اما معیار پذیرش کامل نیست.
- Implemented: کد قابلیت کامل شده است.
- Tested: تست واقعی مرتبط موفق اجرا شده است.
- Released: Tag/Release منتشر شده است.
