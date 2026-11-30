# قراردادهای API

> سرور در نسخه اولیه الزامی نیست. این سند برای آماده‌سازی اتصال آینده است؛ Endpointها هنوز تصویب نشده‌اند.

## اصول
- API و احراز هویت سروری فقط برای قابلیت‌های آنلاین لازم‌اند؛ استفاده محلی نباید به API یا حساب آنلاین وابسته باشد.
- ارسال دفتر محلی به سرور باید با اقدام و رضایت صریح کاربر آغاز شود.
- جهت‌گیری احراز هویت آنلاین آینده Passkey-first است و به Backend سازگار با جریان ثبت و اعتبارسنجی Passkey نیاز دارد.
- Endpointها و قراردادهای OTP فقط در صورت تصویب جداگانه و انتخاب سرویس‌دهنده ارسال پیامک/ایمیل تعریف می‌شوند؛ در حال حاضر زیرساخت ارسال وجود ندارد و OTP در محدوده فعلی نیست.
- نسخه API مشخص باشد؛ پیشنهاد اولیه /api/v1.
- مدل API از مدل دیتابیس داخلی جدا باشد.
- هر درخواست باید هویت حساب آنلاین صاحب برنامه را بررسی کند و فقط به دفترهای متعلق به همان حساب دسترسی دهد.
- عملیات نوشتن مالی Idempotency Key داشته باشد.
- خطا ساختار پایدار و قابل ترجمه داشته باشد.
- Pagination برای مجموعه‌های بزرگ تعریف شود.
- زمان فنی استاندارد و مستقل از نمایش شمسی باشد.
- مبلغ همراه Currency Code و واحد دقیق منتقل شود.
- تغییر ناسازگار نسخه‌گذاری و مهاجرت مستند داشته باشد.

## حوزه‌ها
Authentication، Personal Devices، Personal Books، Parties، Chart of Accounts، Journal Entries، Ledger، Financial Accounts، Transactions، Transfers، Receivables، Payables، Settlements، Cheques، Loans، Installments، Invoices، Products، Inventory، Reports، Attachments، Reminders، Personal Sync، Conflict Resolution و Backup.

## خطا
- code: کد پایدار ماشین‌خوان
- message: پیام قابل نمایش/ترجمه
- details: جزئیات اعتبارسنجی بدون افشای داده حساس
- traceId: شناسه پیگیری

## موارد باز
Backend، Hosting، Auth، مالکیت حساب شخصی، REST یا گزینه دیگر، تاریخ/پول، فایل، Sync، Rate Limit و Audit.
