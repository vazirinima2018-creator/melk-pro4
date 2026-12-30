# MELK PRO (ملک پرو) — نسخه بومی اندروید (Kotlin + Jetpack Compose)

این پروژه کاملاً آفلاین (Offline-First) و بدون نیاز به اینترنت طراحی شده است.

## مشخصات فنی
- زبان: Kotlin 2.0.20
- رابط کاربری: Jetpack Compose + Material 3 (RTL کامل)
- دیتابیس محلی: Room / SQLite (۲۱ جدول با Multi-Agency Isolation و Soft Delete)
- امنیت: PBKDF2WithHmacSHA256 (120,000 تکرار) + Android Keystore AES-256-GCM
- بیلد خودکار APK: گیت‌هاب اکشنز (.github/workflows/build-apk.yml) با خروجی Split ABI + Universal APK

## نحوه دریافت فایل APK
1. این پوشه را در یک مخزن (Repository) در GitHub آپلود/پوش کنید.
2. وارد تب **Actions** شوید؛ ورک‌فلو `Build MELK PRO APK` به‌صورت خودکار اجرا می‌شود.
3. پس از پایان بیلد، فایل‌های APK آماده نصب (Universal و Split ABI) را از بخش **Artifacts** دانلود و روی گوشی اندروید نصب کنید.
4. یا پروژه را مستقیماً در **Android Studio (JDK 17)** باز کرده و `Build > Build APK(s)` را بزنید.
