# معماری کلان

> اصول معماری پیشنهادی‌اند؛ انتخاب فناوری و جزئیات اجرایی پس از Discovery انجام می‌شود.

## اصول
1. Local-First: عملیات اصلی بدون اینترنت.
2. Separation of Concerns: UI مستقیماً به DB/API وابسته نباشد.
3. Single Source of Truth برای داده مشترک.
4. مرزهای ماژولار بین دفتر، Ledger، تراکنش، طرف‌حساب، چک، اقساط و گزارش.
5. Accounting Integrity: سند و ردیف‌های آن اتمیک و قابل حسابرسی.
6. API-Ready: اتصال سرور آینده بدون بازنویسی UI/Domain.
7. Testability: قواعد مالی مستقل از Android Framework باشند.

## لایه‌های پیشنهادی
- Presentation: صفحه‌ها، State و تعامل کاربر.
- Domain: مدل‌ها، قواعد حسابداری و Use Caseها.
- Data: Repository، Data Source محلی و Migration.
- Infrastructure: فایل، اعلان، رمزنگاری، زمان‌بندی و شبکه.
- Sync: Outbox، دریافت تغییرات، Idempotency و حل تعارض.

## مرزهای دامنه
- Identity & Workspace
- Ledger & Chart of Accounts
- Money Management
- Parties
- Receivables & Payables
- Cheques & Instruments
- Loans & Installments
- Commerce & Inventory
- Reporting
- Documents & Reminders
- Backup & Sync

## مسیر داده
UI → Use Case → Repository Interface → Local Data Source

در آینده:
Sync Engine ↔ Remote API ↔ Server Data Store

UI نباید از محل ذخیره‌سازی آگاه باشد. آدرس سرور باید در تنظیمات زیرساختی قرار گیرد.

## اصول مالی
- رویداد مالی و سند حسابداری در مرز تراکنشی سازگار ثبت شوند.
- سند قطعی توازن داشته باشد.
- اصلاح سند قطعی با سند اصلاحی و سابقه انجام شود.
- انتقال بین دو حساب یک عملیات واحد باشد.
- شناسه عملیات برای جلوگیری از ثبت دوباره حفظ شود.

## چنددفتره
هر داده به دفتر مربوط باشد؛ مجوز از عضویت همان دفتر استخراج شود. تغییرات مشترک نویسنده، زمان و نسخه داشته باشند.

## موارد باز
زبان و UI Toolkit، دیتابیس، Backend، احراز هویت، مدیریت کلید، حل تعارض و ساختار بسته‌ها.
