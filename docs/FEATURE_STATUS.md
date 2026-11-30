# وضعیت قابلیت‌ها

> وضعیت واقعی کد و تست‌ها باید جدا از هم گزارش شود. Build موفق به‌تنهایی به معنی تست نصب واقعی نیست.

| قابلیت | نسخه | اولویت | وضعیت | وابستگی |
|---|---|---|---|---|
| ساختار Native Android و چند دفتر | 0.1.0 | P0 | In progress؛ تست دستگاه باقی است | Room و Book |
| قفل PIN و زیست‌سنجی | 0.1.0 | P0 | Planned | Android Keystore |
| Backup/Restore محلی | 0.1.0 | P0 | Planned | Room و فایل نسخه‌دار |
| حساب‌های پایه و مانده‌گیری | 0.2.0 | P0 | Tested (CI) | Account و JournalLine |
| دریافت، پرداخت و انتقال | 0.2.0 | P0 | Tested (CI) | LedgerRepository |
| داشبورد و صفحات مالی پایه | 0.2.0 | P0 | Tested (CI) | Book و Ledger |
| مدیریت طرف‌حساب و پرونده مالی | 0.3.0 | P0 | Tested (CI) | Party و JournalEntryParty |
| اتصال شخص به دریافت/پرداخت | 0.3.0 | P0 | Tested (CI) | LedgerRepository |
| ثبت طلب و بدهی با سررسید | 0.3.0 | P0 | In progress | Party، Account و Obligation |
| تسویه کامل و جزئی | 0.3.0 | P0 | In progress | Settlement و JournalEntry |
| کنترل مانده و جلوگیری از تسویه بیش از بدهی | 0.3.0 | P0 | In progress | ObligationRepository |
| گزارش پایه و تراز آزمایشی | 0.3.0 | P0 | Planned | Ledger |
| کدینگ قابل ویرایش و دوره مالی | 0.3.0 | P0 | Planned | Chart of Accounts و FiscalPeriod |
| چک و راس‌گیری | 0.4.0 | P1 | Planned | Accounts و Parties |
| تقویم و یادآور | 0.4.0 | P1 | Planned | Dates و WorkManager |
| وام و اقساط | 0.5.0 | P1 | Planned | Ledger و Reminder |
| خرید، فروش و فاکتور | 0.5.0 | P1 | Planned | Party و Accounts |
| کالا و انبار | 0.6.0 | P2 | Planned | Invoice و Inventory |
| پروژه و بودجه | 0.6.0 | P2 | Planned | Transactions |
| گزارش پیشرفته و اهداف | 0.7.0 | P2 | Planned | Ledger و Reports |
| OCR، ثبت سریع، دستیار و ویجت | 0.8.0 | P2 | Planned | Data و Android |
| حساب آنلاین و Sync شخصی | 0.9.0 یا بعدتر | P2 | Deferred | Backend و Passkey |

## CI

- CI دفترکل و داشبورد: Run 46405910934 — موفق.
- CI طرف‌حساب: Run 46411273763 — موفق.
- CI طلب/بدهی در شاخه feat/receivables-payables باید اجرا و بررسی شود.
- تست نصب واقعی روی Android 11 و آزمون گوشی/تبلت هنوز انجام نشده است.
