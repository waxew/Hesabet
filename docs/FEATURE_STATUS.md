# وضعیت قابلیت‌ها

> ساخت APK به‌تنهایی به معنی تکمیل و انتشار محصول نیست.

| قابلیت | نسخه | اولویت | وضعیت | وابستگی |
|---|---|---|---|---|
| ساختار Native Android و Gradle Wrapper | 0.1.0 | P0 | Tested (CI پایه) | JDK 17 و AGP |
| GitHub Actions برای Lint، تست و APK | 0.1.0 | P0 | Tested (CI پایه) | Gradle و Android SDK |
| ساخت چند دفتر و انتخاب نوع | 0.1.0 | P0 | In progress | LocalProfile و Book |
| رابط فارسی و RTL | 0.1.0 | P0 | In progress | Compose |
| قفل PIN و زیست‌سنجی | 0.1.0 | P0 | Planned | Android Keystore و BiometricPrompt |
| Backup/Restore محلی | 0.1.0 | P0 | Planned | Room و فایل نسخه‌دار |
| حساب‌های پایه و مانده‌گیری | 0.2.0 | P0 | Tested (CI) | Account و JournalLine |
| ثبت دریافت، پرداخت و انتقال | 0.2.0 | P0 | Tested (CI) | LedgerRepository |
| سند دوطرفه و کنترل توازن | 0.2.0 | P0 | Tested (CI) | JournalEntry و JournalLine |
| داشبورد و ناوبری اصلی | 0.2.0 | P0 | Tested (CI) | Book و Ledger |
| مدیریت طرف‌حساب‌ها | 0.3.0 | P0 | In progress | Book، Party و PartyRole |
| پرونده مالی و گردش طرف‌حساب | 0.3.0 | P0 | In progress | JournalEntryParty و Ledger |
| اتصال طرف‌حساب به دریافت/پرداخت | 0.3.0 | P0 | In progress | LedgerRepository |
| کدینگ قابل ویرایش و دوره مالی | 0.3.0 | P0 | Planned | Chart of Accounts و FiscalPeriod |
| بدهی، طلب و تسویه جزئی | 0.3.0 | P0 | Planned | Party و Ledger |
| گزارش پایه و تراز آزمایشی | 0.3.0 | P0 | Planned | Ledger |
| چک و راس‌گیری | 0.4.0 | P1 | Planned | Accounts و Parties |
| تقویم و یادآور | 0.4.0 | P1 | Planned | Dates و WorkManager |
| وام و اقساط | 0.5.0 | P1 | Planned | Ledger و Reminder |
| خرید، فروش و فاکتور | 0.5.0 | P1 | Planned | Party و Accounts |
| کالا و انبار | 0.6.0 | P2 | Planned | Invoice و Inventory |
| پروژه و بودجه | 0.6.0 | P2 | Planned | Transactions |
| گزارش پیشرفته و اهداف | 0.7.0 | P2 | Planned | Ledger و Reports |
| OCR، ثبت سریع، دستیار و ویجت | 0.8.0 | P2 | Planned | Data و Android |
| حساب آنلاین و Sync شخصی | 0.9.0 یا بعدتر | P2 | Deferred | Backend و Passkey |

## وضعیت CI

- CI پایه Foundation در Run 46402344644 موفق بوده است.
- CI دفترکل و داشبورد در Run 46405910934 موفق بوده است.
- قابلیت‌های طرف‌حساب در شاخه feat/parties-ledger ثبت شده‌اند؛ CI شاخه جدید هنوز باید اجرا و بررسی شود.
- تست نصب واقعی روی Android 11 و آزمون گوشی/تبلت هنوز انجام نشده است.

## قواعد وضعیت

- In progress: کد در شاخه توسعه ثبت شده اما معیار پذیرش کامل نیست.
- Implemented: کد قابلیت کامل شده است.
- Tested: تست واقعی مرتبط موفق اجرا شده است.
- Released: Tag/Release منتشر شده است.
