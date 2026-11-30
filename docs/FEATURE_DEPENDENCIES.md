# وابستگی قابلیت‌ها

| قابلیت | وابسته به | داده/قرارداد مشترک | اثر تغییر |
|---|---|---|---|
| داشبورد | Book، Ledger، Account و JournalEntry | مانده و خلاصه دفتر | تغییر مانده روی کارت موجودی و گزارش اثر دارد |
| دفترها | LocalProfile خصوصی | Book ID و Local Owner | هر کاربر چند دفتر مستقل دارد |
| حساب‌ها | Book و JournalLine | Account ID، ماهیت و کد حساب | تغییر ماهیت روی مانده و گزارش اثر دارد |
| سند | Account و JournalEntry/Line | توازن بدهکار/بستانکار | سند نامتوازن نباید ثبت شود |
| طرف‌حساب | Book و PartyRole | Party ID و نقش‌ها | داده هر دفتر مستقل است |
| پرونده طرف‌حساب | Party، JournalEntryParty و Ledger | Party ID و گردش مالی | تراکنش‌های مرتبط در پرونده شخص نمایش داده می‌شوند |
| دریافت/پرداخت | حساب دارایی، حساب درآمد/هزینه و Party اختیاری | JournalEntry و JournalEntryParty | اتصال شخص در همان تراکنش اتمیک ذخیره می‌شود |
| انتقال | دو حساب دارایی | JournalEntry و دو JournalLine | طرف‌حساب در نسخه فعلی برای انتقال مجاز نیست |
| طلب/بدهی آینده | Party، Account و Settlement | Receivable/Payable | باید به سند دفتر کل متصل شود |
| چک آینده | Party، Account و سررسید | Cheque ID | وصول/برگشت اثر مالی دارد |
| گزارش | Ledger و JournalLine | Query Contract | باید با دفتر کل تطبیق داشته باشد |
| Backup | DB، فایل و Schema | Backup Manifest | تغییر Schema روی Restore اثر دارد |

## قواعد

- UI مستقیماً به UI صفحه دیگر یا دیتابیس وابسته نشود.
- داده مشترک از Repository/Use Case دریافت شود.
- تغییر مدل مالی اثر بر Ledger، مانده، گزارش و Backup را بررسی کند.
- جداسازی دفترها در تمام Queryها رعایت شود.
- تغییر Schema نیازمند بررسی Migration و Restore است.
