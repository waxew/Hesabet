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
8. Local Identity مستقل از Server Identity باشد؛ ساخت و استفاده از دفتر محلی نباید به سرویس احراز هویت وابسته شود.

## لایه‌های پیشنهادی
- Presentation: صفحه‌ها، State و تعامل کاربر.
- Domain: مدل‌ها، قواعد حسابداری و Use Caseها.
- Data: Repository، Data Source محلی و Migration.
- Infrastructure: فایل، اعلان، رمزنگاری، زمان‌بندی و شبکه.
- Identity: پروفایل محلی و حساب آنلاین به‌صورت دو مفهوم مجزا.
- Sync: Outbox، دریافت تغییرات، Idempotency و حل تعارض.

## مرزهای دامنه
- Local Identity & Workspace
- Online Identity & Membership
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

## مسیر داده محلی
UI → Use Case → Repository Interface → Local Data Source

مسیر آنلاین در آینده:
Sync Engine → Remote API → Server Data Store

UI نباید از محل ذخیره‌سازی آگاه باشد. آدرس سرور باید در تنظیمات زیرساختی قرار گیرد.

## هویت و مجوز
- عملیات محلی از پروفایل/نصب محلی و قواعد مالکیت دفتر استفاده می‌کنند؛ نه از Session سروری.
- عملیات آنلاین علاوه بر وضعیت محلی، نیازمند هویت و مجوز معتبر سرور هستند.
- مجوزهای دفتر باید در Domain کنترل شوند؛ مخفی کردن دکمه در UI کافی نیست.
- عضویت سروری نباید مالکیت یا دسترسی محلی به داده را بی‌صدا از بین ببرد.

## اصول مالی
- رویداد مالی و سند حسابداری در مرز تراکنشی سازگار ثبت شوند.
- سند قطعی توازن داشته باشد.
- اصلاح سند قطعی با سند اصلاحی و سابقه انجام شود.
- انتقال بین دو حساب یک عملیات واحد باشد.
- شناسه عملیات برای جلوگیری از ثبت دوباره حفظ شود.

## چنددفتره
هر داده به دفتر مربوط باشد؛ مجوز از عضویت همان دفتر استخراج شود. تغییرات مشترک نویسنده، زمان و نسخه داشته باشند.

## موارد باز
زبان و UI Toolkit، دیتابیس، Backend، روش احراز هویت آنلاین، مدیریت کلید، مدل پروفایل محلی، حل تعارض و ساختار بسته‌ها.
