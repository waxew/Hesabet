# استاندارد کار با GitHub

## Branch
- main: شاخه پایدار
- feat/<topic>: قابلیت
- fix/<topic>: رفع اشکال
- docs/<topic>: مستندات
- refactor/<topic>: بازآرایی
- test/<topic>: تست
- chore/<topic>: نگهداری
- release/<version>: آماده‌سازی انتشار

نام شاخه انگلیسی و kebab-case باشد.

## Commit
Conventional Commits:
type(scope): توضیح کوتاه فارسی

نوع‌ها: feat, fix, docs, refactor, test, build, ci, chore, perf, revert.

## Issue
هر قابلیت یا اشکال مهم Issue داشته باشد. مسئله، نقش کاربر، رفتار و معیار پذیرش مشخص شود. قابلیت پیشنهادی تعهد انتشار نیست. داده واقعی و حساس در Issue ممنوع است. آسیب‌پذیری از مسیر خصوصی گزارش شود.

## Pull Request
PR به main، با هدف محدود، شرح تغییر، اثر وابستگی، تست و مستندات. تغییرات مالی، DB، API و Sync بازبینی شوند. Breaking Change و Migration مشخص شود.

## Labelهای پیشنهادی
نوع: feature, bug, documentation, refactor, security, performance, testing.
اولویت: priority:P0, priority:P1, priority:P2.
وضعیت: status:discovery, status:planned, status:in-progress, status:blocked.
دامنه: area:accounting, area:ledger, area:sync, area:ui, area:security, area:database.

این Labelها باید جداگانه در تنظیمات مخزن ایجاد شوند؛ این سند فقط نام‌گذاری را تعریف می‌کند.

## Milestone و Release
برای هر نسخه Milestone بسازید؛ Issueها را به نسخه مرتبط کنید؛ Release از Tag مشخص و پس از QA منتشر شود؛ Changelog و Migration را اعلام کنید.

## امنیت مخزن
Secret و keystore در Git ممنوع. دسترسی بر اساس حداقل نیاز باشد. Public بودن مخزن License ایجاد نمی‌کند.
