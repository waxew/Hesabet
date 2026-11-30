# طرح پایگاه داده

> دیتابیس محلی Room است. نسخه ۴ شامل دفتر، دفترکل، طرف‌حساب، تعهد مالی و تسویه است.

## جداول اصلی

### local_profiles و books
پروفایل یکتای نصب و دفترهای مستقل متعلق به همان پروفایل.

### accounts
کد حساب، عنوان، نوع، ماهیت بدهکار/بستانکار و دفتر مالک.

### journal_entries و journal_lines
سند مالی و ردیف‌های بدهکار/بستانکار؛ منبع حقیقت مانده حساب.

### parties و party_roles
اطلاعات اشخاص/شرکت‌ها و نقش‌های هر طرف‌حساب.

### journal_entry_parties
اتصال اختیاری هر سند به حداکثر یک طرف‌حساب.

### obligations
- obligationId، bookId، partyId.
- typeCode: RECEIVABLE یا PAYABLE.
- title، description، originalAmount.
- dueAt: سررسید اختیاری.
- createdAt، updatedAt و isArchived.
- مانده از originalAmount منهای مجموع Settlementها محاسبه می‌شود؛ مانده به‌صورت مستقل و قابل ناسازگاری ذخیره نمی‌شود.

### settlements
- settlementId، obligationId و journalEntryId.
- amount، occurredAt، notes و createdAt.
- هر تسویه به یک سند دفترکل متصل است.
- قید یکتایی journalEntryId از اتصال چند Settlement به یک سند جلوگیری می‌کند.

## حساب‌های کنترلی

| کد | عنوان | نوع | ماهیت |
|---|---|---|---|
| 1101 | مطالبات از اشخاص | ASSET | DEBIT |
| 2001 | بدهی به اشخاص | LIABILITY | CREDIT |

## قواعد مالکیت و ارتباط

- هر Obligation متعلق به یک Book و یک Party همان Book است.
- هر Settlement به یک Obligation و یک JournalEntry متصل است.
- حذف فیزیکی تعهد و تسویه در UI ارائه نمی‌شود؛ بایگانی نرم است.
- داده‌های دفترهای دیگر نباید در Queryها یا عملیات نوشتن قابل دسترسی باشند.

## Migration

- نسخه ۱: LocalProfile و Book.
- نسخه ۲: Account، JournalEntry و JournalLine.
- نسخه ۳: Party، PartyRole و JournalEntryParty.
- نسخه ۴: Obligation و Settlement.
- Migration 3 به 4 جدول‌ها و Indexهای جدید را ایجاد می‌کند و داده قبلی را حذف نمی‌کند.
