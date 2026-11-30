# وضعیت قابلیت‌ها

> وضعیت واقعی کد و تست‌ها جدا از هم گزارش می‌شود. Build موفق به‌تنهایی به معنی تست نصب واقعی نیست.

| قابلیت | نسخه | اولویت | وضعیت | وابستگی |
|---|---|---|---|---|
| ساختار Native Android و چند دفتر | 0.1.0 | P0 | CI موفق؛ تست دستگاه باقی است | Room و Book |
| قفل PIN و زیست‌سنجی | 0.1.x | P0 | Planned | Android Keystore |
| Backup/Restore محلی | 0.1.x | P0 | Planned | Room و فایل نسخه‌دار |
| حساب‌های پایه و مانده‌گیری | 0.2.0 | P0 | Tested (CI) | Account و JournalLine |
| دریافت، پرداخت و انتقال | 0.2.0 | P0 | Tested (CI) | LedgerRepository |
| داشبورد و صفحات مالی پایه | 0.2.0 | P0 | Tested (CI) | Book و Ledger |
| مدیریت طرف‌حساب و پرونده مالی | 0.3.0 | P0 | Tested (CI) | Party و JournalEntryParty |
| اتصال شخص به دریافت/پرداخت | 0.3.0 | P0 | Tested (CI) | LedgerRepository |
| ثبت طلب و بدهی با سررسید | 0.3.1 | P0 | Tested (CI) | Party، Account و Obligation |
| تسویه کامل و جزئی | 0.3.1 | P0 | Tested (CI) | Settlement و JournalEntry |
| کنترل مانده و جلوگیری از تسویه بیش از مانده | 0.3.1 | P0 | Tested (CI) | ObligationRepository |
| تفکیک موجودی نقدی از مطالبات و بدهی‌ها | 0.3.1 | P0 | Tested (CI) | Account و CashFlowSummary |
| گزارش پایه و تراز آزمایشی | بعدی | P0 | Planned | Ledger |
| کدینگ قابل ویرایش و دوره مالی | بعدی | P0 | Planned | Chart of Accounts و FiscalPeriod |
| چک و راس‌گیری | 0.4.x | P1 | Planned | Accounts و Parties |
| تقویم و یادآور | 0.4.x | P1 | Planned | Dates و WorkManager |
| وام و اقساط | 0.5.x | P1 | Planned | Ledger و Reminder |
| خرید، فروش و فاکتور | 0.5.x | P1 | Planned | Party و Accounts |
| کالا و انبار | 0.6.x | P2 | Planned | Invoice و Inventory |
| پروژه و بودجه | 0.6.x | P2 | Planned | Transactions |
| گزارش پیشرفته و اهداف | 0.7.x | P2 | Planned | Ledger و Reports |
| OCR، ثبت سریع، دستیار و ویجت | 0.8.x | P2 | Planned | Data و Android |
| حساب آنلاین و Sync شخصی | 0.9.x یا بعدتر | P2 | Deferred | Backend و Passkey |

## CI نسخه 0.3.1

- Run: 46416138904
- نتیجه: success
- Lint: success
- Unit Tests: success
- assembleDebug: success
- بارگذاری Artifact: success
- تست نصب واقعی روی Android 11 و آزمون گوشی/تبلت هنوز انجام نشده است.

## قواعد وضعیت

- Planned: هنوز پیاده‌سازی نشده است.
- In progress: کد در شاخه توسعه ثبت شده اما معیار پذیرش کامل نیست.
- Implemented: پیاده‌سازی انجام شده ولی آزمون مرتبط کامل نیست.
- Tested (CI): بررسی‌های خودکار تعریف‌شده موفق بوده‌اند.
- Device-tested: روی دستگاه واقعی آزموده شده است.
- Released: Tag/Release پایدار منتشر شده است.
