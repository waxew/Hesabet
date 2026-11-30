# وضعیت قابلیت‌ها

> وضعیت‌های این سند نیازمندی و اولویت را نشان می‌دهند، نه اینکه کد پیاده‌سازی شده باشد. MVP پیشنهادی نسخه 0.3.0 است و هنوز به تأیید کاربر نیاز دارد.

| قابلیت | نسخه پیشنهادی | اولویت | وضعیت | وابستگی |
|---|---|---|---|---|
| استفاده محلی بدون ثبت‌نام | 0.1.0 | P0 | نیازمندی تأییدشده | Local Profile و Room |
| یک کاربر خصوصی در هر نصب | 0.1.0 | P0 | نیازمندی تأییدشده | امنیت محلی |
| چند دفتر با نوع انتخابی | 0.1.0 | P0 | نیازمندی تأییدشده | Book و BookSettings |
| پشتیبانی گوشی/تبلت و RTL | 0.1.0 | P0 | نیازمندی تأییدشده | Design System |
| قفل PIN، زیست‌سنجی و مخفی‌سازی مبلغ | 0.1.0 | P0 | نیازمندی تأییدشده | Android Keystore و BiometricPrompt |
| Backup/Restore محلی | 0.1.0 | P0 | پیشنهاد MVP | Room و Backup Manifest |
| کدینگ و موتور سند دوطرفه | 0.2.0 | P0 | دامنه تأییدشده؛ قواعد تخصصی باز | Chart of Accounts |
| دوره مالی و تراز آزمایشی | 0.2.0 | P0 | پیشنهاد MVP | Ledger |
| حساب‌ها و صندوق | 0.3.0 | P0 | پیشنهاد MVP | Ledger |
| طرف‌حساب | 0.3.0 | P0 | پیشنهاد MVP | Book |
| درآمد، هزینه و انتقال | 0.3.0 | P0 | پیشنهاد MVP | Financial Accounts و Ledger |
| بدهی، طلب و تسویه جزئی | 0.3.0 | P0 | پیشنهاد MVP | Party و Ledger |
| داشبورد و گزارش پایه | 0.3.0 | P0 | پیشنهاد MVP | Ledger و Transactions |
| چک و راس‌گیری | 0.4.0 | P1 | Planned | Accounts و Parties |
| تقویم و یادآور | 0.4.0 | P1 | Planned | Dates و WorkManager |
| وام و اقساط | 0.5.0 | P1 | Planned | Ledger و Reminder |
| خرید، فروش و فاکتور | 0.5.0 | P1 | Planned | Party و Accounts |
| کالا و انبار | 0.6.0 | P2 | Planned | Invoice و Inventory |
| پروژه و بودجه | 0.6.0 | P2 | Planned | Transactions |
| گزارش پیشرفته و اهداف | 0.7.0 | P2 | Planned | Ledger و Reports |
| OCR و ثبت سریع | 0.8.0 | P2 | Planned | Files و Review |
| دستیار هوشمند و ویجت | 0.8.0 | P2 | Planned | Data و Android |
| حساب آنلاین و Sync شخصی | 0.9.0 یا بعدتر | P2 | موکول‌شده | Backend و Passkey |
| OTP پیامکی/ایمیلی | نامشخص | P2 | Deferred | تصمیم مستقل و زیرساخت ارسال؛ فعلاً وجود ندارد |

## وضعیت‌ها
Discovery، Planned، In progress، Implemented، Tested، Blocked، Deferred، Released.

## قواعد
- فقط پس از تأیید Blueprint، وضعیت قابلیت‌های MVP به Planned تبدیل شود.
- Implemented فقط پس از تکمیل کد ثبت شود.
- Tested فقط پس از اجرای واقعی تست ثبت شود.
- Released فقط پس از انتشار Tag/Release ثبت شود.
