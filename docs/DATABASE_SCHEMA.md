# طرح پایگاه داده

> مدل مفهومی اولیه است و Schema نهایی پس از Discovery و تأیید Blueprint طراحی می‌شود.

## اصول
- داده مالی به دفتر مربوط باشد، مگر داده صریحاً سراسری.
- شناسه پایدار و یکتا برای Sync آینده.
- مبلغ با نوع عددی دقیق و Currency Code ذخیره شود؛ Float/Double ممنوع.
- تومان و ریال بدون واحد مبنا و تبدیل صریح با هم جمع نشوند.
- زمان فنی و تاریخ رویداد مالی تفکیک شوند.
- تاریخ شمسی قالب نمایش/ورود است؛ ذخیره‌سازی مستقل از قالب نمایشی باشد.
- داده قطعی بدون سابقه حذف یا بازنویسی نشود.
- Migration نسخه‌دار و آزموده باشد.

## موجودیت‌های مفهومی

### هویت و دفتر
User، Book، Membership، Role، Permission، Device.

### حسابداری
FiscalPeriod، Account، JournalEntry، JournalLine، AccountingDimension.

### مدیریت مالی
FinancialAccount، Transaction، Transfer، Category، Currency، ExchangeRate.

### اشخاص و تعهدات
Party، Receivable، Payable، Settlement، Cheque، Loan، InstallmentPlan، Installment.

### تجارت
Invoice، InvoiceLine، Product، Service، Inventory، InventoryMovement، Project.

### زیرساخت
Attachment، Reminder، RecurringRule، AuditEvent، SyncOutbox، SyncCursor/Revision، BackupManifest.

## روابط
- هر Book چند Membership، Account، Party و JournalEntry دارد.
- هر JournalEntry متعلق به یک Book و دوره مالی است و چند JournalLine دارد.
- هر JournalLine به یک Account متصل است.
- رویداد کسب‌وکاری می‌تواند یک یا چند سند حسابداری ایجاد کند.
- Settlement می‌تواند پرداخت را به یک یا چند تعهد تخصیص دهد.
- Cheque می‌تواند به Party، حساب، تعهد، فاکتور و سند مرتبط شود.

## قیود
- سند قطعی حداقل دو ردیف معتبر داشته باشد.
- مجموع بدهکار و بستانکار طبق قواعد ارز برابر باشد.
- ردیف سند به حساب معتبر همان دفتر و دوره مجاز ارجاع دهد.
- انتقال اتمیک و غیرتکراری باشد.
- اضافه‌پرداخت صریحاً مدل شود.
- بایگانی یا حذف طرف‌حساب، تاریخچه سند را از بین نبرد.
- کنترل دسترسی در تمام Queryها و عملیات نوشتن اعمال شود.

## موارد باز
دیتابیس، ID strategy، دقت ارز، نقدی/تعهدی، چندارزی، کدینگ پایه، نگهداری و حذف، ایندکس‌ها و مدل Revision.
