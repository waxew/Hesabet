# طرح پایگاه داده

> پیاده‌سازی محلی فعلی با Room انجام می‌شود. Schema نسخه ۲ شامل پروفایل، دفتر، حساب و سند حسابداری است. موجودیت‌های آینده هنوز پیاده‌سازی نشده‌اند.

## اصول

- داده مالی به دفتر مربوط باشد.
- شناسه پایدار و یکتا برای توسعه Sync آینده.
- مبلغ با عدد صحیح Long و واحد پایه دفتر ذخیره شود؛ Float/Double برای پول ممنوع.
- تومان و ریال بدون تبدیل صریح با هم جمع نشوند.
- زمان فنی و زمان وقوع رویداد مالی تفکیک شوند.
- Migration نسخه‌دار و آزموده باشد.
- داده هر دفتر از دفترهای دیگر همان کاربر جدا بماند.

## جداول پیاده‌سازی‌شده

### local_profiles
- profileKey: کلید ثابت پروفایل یکتای نصب.
- profileId: شناسه UUID پروفایل محلی.
- createdAt: زمان ایجاد.

### books
- bookId: شناسه دفتر.
- ownerProfileId: مالک محلی دفتر.
- name، typeCode، baseMoneyUnit.
- createdAt، updatedAt و isArchived.

### accounts
- accountId، bookId، code و name.
- typeCode: ASSET، LIABILITY، EQUITY، INCOME یا EXPENSE.
- normalBalance: DEBIT یا CREDIT.
- sortOrder، isSystem و isArchived.
- قید یکتایی code در هر Book.

### journal_entries
- entryId، bookId، title، description.
- kindCode: INCOME، EXPENSE، TRANSFER یا OPENING.
- amount: عدد صحیح Long در واحد پایه دفتر.
- occurredAt و createdAt.

### journal_lines
- lineId، entryId و accountId.
- debitAmount و creditAmount به‌صورت Long غیرمنفی.
- هر ردیف فقط یکی از دو سمت بدهکار یا بستانکار را مقداردهی می‌کند.

## حساب‌های سیستمی اولیه هر دفتر

| کد | عنوان | نوع | ماهیت |
|---|---|---|---|
| 1001 | صندوق نقدی | ASSET | DEBIT |
| 1002 | حساب بانکی | ASSET | DEBIT |
| 1003 | کیف پول | ASSET | DEBIT |
| 3001 | سرمایه اولیه | EQUITY | CREDIT |
| 4001 | درآمد | INCOME | CREDIT |
| 5001 | هزینه | EXPENSE | DEBIT |

این حساب‌ها در اولین انتخاب دفتر به‌صورت Idempotent ایجاد می‌شوند.

## قواعد ارتباطی

- هر Book چند Account و JournalEntry دارد.
- هر JournalEntry چند JournalLine دارد.
- هر JournalLine به یک Account متصل است.
- Repository پیش از ثبت، تعلق حساب به همان Book را کنترل می‌کند.
- سند و ردیف‌هایش در یک تراکنش دیتابیس ثبت می‌شوند.
- حساب‌های سیستمی در نسخه فعلی قابل حذف نیستند.

## Migration

- نسخه ۱: LocalProfile و Book.
- نسخه ۲: Account، JournalEntry و JournalLine.
- Migration MIGRATION_1_2 جدول‌ها و Indexهای نسخه ۲ را ایجاد می‌کند.

## موجودیت‌های آینده

Party، Receivable، Payable، Settlement، Cheque، Loan، Installment، Invoice، Product، Inventory، Project، Budget، Attachment، Reminder، AuditEvent و BackupManifest هنوز پیاده‌سازی نشده‌اند.
