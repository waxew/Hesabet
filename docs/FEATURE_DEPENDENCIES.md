# وابستگی قابلیت‌ها

| قابلیت | وابسته به | داده/قرارداد مشترک | اثر تغییر |
|---|---|---|---|
| داشبورد | Book، Ledger و حساب‌های نقدی | Cash Balance | مطالبات نباید به‌عنوان موجودی نقدی نمایش داده شوند |
| کدینگ حساب | Book و Account | accountId، parentAccountId، allowPosting و isCashAccount | تغییر حساب بر ثبت سند، مانده، گزارش و انتخاب حساب نقدی اثر دارد |
| دریافت/پرداخت | حساب نقدی، Ledger و Party اختیاری | JournalEntry/Line و JournalEntryParty | خلاصه طرف‌حساب و موجودی نقدی به‌روز می‌شود |
| انتقال | دو حساب با isCashAccount=true | دو JournalLine | انتقال درآمد یا هزینه نیست |
| طرف‌حساب | Book و PartyRole | Party ID | هر طرف‌حساب متعلق به یک دفتر است |
| طلب/بدهی | Party، حساب کنترلی و Ledger | Obligation ID | ایجاد تعهد موجودی نقدی را تغییر نمی‌دهد |
| تسویه | Obligation، حساب نقدی و JournalEntry | Settlement ID | مانده تعهد و موجودی نقدی هم‌زمان تغییر می‌کند |
| تراز آزمایشی | Book، Account و JournalLine | TrialBalanceRow | همه حساب‌های تاریخی از جمله حساب بایگانی‌شده لحاظ می‌شوند |
| درآمد و هزینه | Account، JournalEntry و JournalLine | IncomeExpenseRow | فقط سرفصل‌های INCOME و EXPENSE در بازه انتخابی تجمیع می‌شوند |
| گردش حساب | Account، JournalLine و JournalEntry | AccountStatementRow | مانده جاری بر اساس ماهیت حساب محاسبه می‌شود |
| خروجی PDF/CSV | ReportExportPayload و FileProvider | فایل گزارش | دسترسی فایل از طریق URI امن و مجوز خواندن انجام می‌شود |
| Backup | DB، فایل و Schema | Backup Manifest | تغییر Schema روی Restore اثر دارد |

## قواعد
- UI مستقیماً به UI صفحه دیگر یا دیتابیس وابسته نشود.
- داده مشترک از Repository دریافت شود.
- مانده نقدی از حساب‌های دارای isCashAccount=true محاسبه شود.
- حساب گروهی allowPosting=false نباید در فرم ثبت سند قابل انتخاب باشد.
- هر Settlement یک سند دفترکل متناظر دارد.
- گزارش‌ها از دفترکل به‌عنوان منبع حقیقت استفاده می‌کنند.
- تغییر Schema نیازمند بررسی Migration و Restore است.
