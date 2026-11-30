# طرح پایگاه داده

> دیتابیس محلی Room است. نسخه فعلی Schema برابر 5 است.

## اصول

- داده مالی به دفتر مربوط باشد.
- شناسه پایدار و یکتا برای توسعه Sync شخصی آینده.
- مبلغ با عدد صحیح Long و واحد پایه دفتر ذخیره شود؛ Float/Double برای پول ممنوع.
- تومان و ریال بدون تبدیل صریح با هم جمع نشوند.
- زمان فنی و زمان وقوع رویداد مالی تفکیک شوند.
- Migration نسخه‌دار و بدون حذف داده قبلی باشد.
- داده هر دفتر از دفترهای دیگر همان نصب جدا بماند.

## جداول

### local_profiles و books
پروفایل یکتای نصب و دفترهای مستقل متعلق به همان پروفایل.

### accounts
- accountId، bookId، code، name.
- typeCode: ASSET، LIABILITY، EQUITY، INCOME یا EXPENSE.
- normalBalance: DEBIT یا CREDIT.
- sortOrder، isSystem و isArchived.
- parentAccountId: شناسه حساب مادر برای ساختار گروهی.
- allowPosting: مشخص می‌کند حساب امکان ثبت مستقیم سند دارد یا حساب گروهی است.
- isCashAccount: مشخص می‌کند حساب از نوع نقدی/بانکی و مجاز برای دریافت، پرداخت و انتقال نقدی است.
- کد حساب در هر دفتر یکتا است.
- در نسخه فعلی حداکثر دو سطح کدینگ پشتیبانی می‌شود.

### journal_entries و journal_lines
سند مالی و ردیف‌های بدهکار/بستانکار؛ منبع حقیقت مانده حساب.

### parties و party_roles
اطلاعات اشخاص/شرکت‌ها و نقش‌های هر طرف‌حساب.

### journal_entry_parties
اتصال اختیاری هر سند به حداکثر یک طرف‌حساب.

### obligations
- obligationId، bookId، partyId.
- typeCode: RECEIVABLE یا PAYABLE.
- title، description، originalAmount و dueAt.
- createdAt، updatedAt و isArchived.
- مانده از اصل مبلغ منهای مجموع Settlementها محاسبه می‌شود.

### settlements
- settlementId، obligationId و journalEntryId.
- amount، occurredAt، notes و createdAt.
- هر تسویه به یک سند دفترکل متصل است.

## حساب‌های کنترلی پیش‌فرض

| کد | عنوان | نوع | ماهیت |
|---|---|---|---|
| 1101 | مطالبات از اشخاص | ASSET | DEBIT |
| 2001 | بدهی به اشخاص | LIABILITY | CREDIT |

## Migrationها

- نسخه ۱: LocalProfile و Book.
- نسخه ۲: Account، JournalEntry و JournalLine.
- نسخه ۳: Party، PartyRole و JournalEntryParty.
- نسخه ۴: Obligation و Settlement.
- نسخه ۵: افزودن parentAccountId، allowPosting و isCashAccount به accounts.
- Migration 4 به 5 حساب‌های نقدی پیش‌فرض قدیمی با کدهای 1001، 1002 و 1003 را دوباره isCashAccount می‌کند تا پس از ارتقا رفتار آن‌ها از بین نرود.

## قواعد حساب

- حساب سیستمی قابل ویرایش ساختاری یا بایگانی نیست.
- حساب دارای سابقه سند فقط از نظر عنوان قابل ویرایش است؛ تغییر کد، نوع، ماهیت، والد، قابلیت ثبت و نقدی بودن رد می‌شود.
- حساب گروهی امکان ثبت مستقیم سند ندارد.
- حساب مادر هنگام داشتن زیرمجموعه از ثبت مستقیم سند خارج می‌شود.
- بایگانی حساب سفارشی دارای زیرمجموعه یا مانده غیرصفر رد می‌شود.
- حساب نقدی باید از نوع دارایی و قابل ثبت سند باشد.
- حساب‌های نقدی سفارشی در محاسبه موجودی و انتخاب حساب نقدی قابل استفاده‌اند.

## قواعد مالکیت

- Party و Obligation هنگام ثبت باید متعلق به همان Book باشند.
- هر Settlement به یک Obligation و یک JournalEntry متصل است.
- بایگانی نرم اطلاعات و گردش قبلی را حذف نمی‌کند.
- داده‌های دفترهای دیگر نباید در Queryها یا عملیات نوشتن قابل دسترسی باشند.
