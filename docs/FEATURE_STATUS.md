# وضعیت قابلیت‌ها

| قابلیت | نسخه | اولویت | وضعیت | وابستگی |
|---|---|---|---|---|
| چند دفتر محلی و رابط فارسی | 0.1.x | P0 | CI موفق؛ تست دستگاه باقی است | Room و Book |
| قفل PIN و زیست‌سنجی | 0.1.x | P0 | Planned | Android Keystore |
| Backup/Restore محلی | 0.1.x | P0 | Planned | Room و فایل نسخه‌دار |
| دفترکل و داشبورد | 0.2.0 | P0 | Tested (CI) | Account و JournalLine |
| طرف‌حساب‌ها | 0.3.0 | P0 | Tested (CI) | Party و JournalEntryParty |
| طلب، بدهی و تسویه | 0.3.1 | P0 | Tested (CI) | Obligation و Settlement |
| تراز آزمایشی | 0.4.0 | P0 | In progress | Ledger و Account |
| گزارش درآمد و هزینه | 0.4.0 | P0 | In progress | Ledger و Account |
| گردش حساب و مانده جاری | 0.4.0 | P0 | In progress | JournalLine و Account |
| فیلتر تاریخ و طرف‌حساب | 0.4.0 | P0 | In progress | Report DAO |
| خروجی PDF و CSV | 0.4.0 | P1 | In progress | Android FileProvider |
| کدینگ قابل ویرایش و دوره مالی | بعدی | P0 | Planned | Chart of Accounts و FiscalPeriod |
| چک و راس‌گیری و یادآور | 0.5.x | P1 | Planned | Accounts و Parties |
| وام، اقساط، خرید و فروش | 0.6.x | P1 | Planned | Ledger و Party |
| کالا، انبار، پروژه و بودجه | 0.7.x | P2 | Planned | Invoice و Transactions |
| تحلیل، دارایی و اهداف | 0.8.x | P2 | Planned | Ledger و Reports |
| OCR، دستیار و ویجت | 0.9.x | P2 | Planned | Data و Android |
| Backend و Sync شخصی اختیاری | 1.1.x یا بعدتر | P2 | Deferred | Backend و Passkey |

## وضعیت CI
- نسخه 0.3.1: Run 46416138904 موفق.
- نسخه 0.4.0: CI در حال رفع خطای کامپایل خروجی PDF است؛ هنوز تأیید نشده است.

## قواعد وضعیت
- Planned: پیاده‌سازی نشده.
- In progress: کد در شاخه توسعه است.
- Tested (CI): تست‌های خودکار موفق.
- Device-tested: روی دستگاه واقعی آزموده شده.
- Released: Tag/Release پایدار منتشر شده.
