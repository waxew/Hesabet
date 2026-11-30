# طرح پایگاه داده

> پیاده‌سازی محلی با Room انجام می‌شود. نسخه ۳ شامل پروفایل، دفتر، حساب، سند حسابداری و طرف‌حساب است.

## اصول

- داده مالی به دفتر مربوط باشد.
- شناسه پایدار و یکتا برای توسعه Sync آینده.
- مبلغ با عدد صحیح Long و واحد پایه دفتر ذخیره شود؛ Float/Double برای پول ممنوع.
- تومان و ریال بدون تبدیل صریح با هم جمع نشوند.
- زمان فنی و زمان وقوع رویداد مالی تفکیک شوند.
- Migration نسخه‌دار و آزموده باشد.
- داده هر دفتر از دفترهای دیگر همان کاربر جدا بماند.

## جداول موجود

### local_profiles
profileKey، profileId و createdAt.

### books
bookId، ownerProfileId، name، typeCode، baseMoneyUnit، createdAt، updatedAt و isArchived.

### accounts
accountId، bookId، code، name، typeCode، normalBalance، sortOrder، isSystem و isArchived.

### journal_entries
entryId، bookId، title، description، kindCode، amount، occurredAt و createdAt.

### journal_lines
lineId، entryId، accountId، debitAmount و creditAmount.

### parties
partyId، bookId، displayName، kindCode، phone، alternatePhone، email، address، nationalId، companyRegistrationNumber، notes، createdAt، updatedAt و isArchived.

### party_roles
جدول واسط نقش‌های هر طرف‌حساب؛ کلید مرکب partyId + roleCode از نقش تکراری جلوگیری می‌کند. نقش‌ها شامل مشتری، تأمین‌کننده، شریک، همکار و سایر هستند.

### journal_entry_parties
- entryId: سند مالی مرتبط؛ کلید اصلی جدول.
- partyId: طرف‌حساب مرتبط.
- هر سند در نسخه فعلی حداکثر به یک طرف‌حساب متصل می‌شود.
- اتصال اختیاری است؛ اسناد قبلی بدون طرف‌حساب باقی می‌مانند.

## Migration

- نسخه ۱: LocalProfile و Book.
- نسخه ۲: Account، JournalEntry و JournalLine.
- نسخه ۳: Party، PartyRole و JournalEntryParty.
- Migration 2 به 3 داده‌های موجود را حذف یا بازنویسی نمی‌کند.

## قواعد مالکیت

- Party هنگام ثبت تراکنش باید متعلق به همان Book باشد.
- Repository پیش از ایجاد پیوند، تعلق Party به دفتر را کنترل می‌کند.
- بایگانی Party اطلاعات و گردش قبلی را حذف نمی‌کند.
- اسناد و ردیف‌های دفتر کل منبع حقیقت محاسبه مانده حساب هستند.
