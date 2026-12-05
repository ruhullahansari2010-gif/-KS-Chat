KS Chat 1.0 — تغییر یافته از Meshenger 4.4.9
منبع: https://github.com/meshenger-app/meshenger-android
مجوز: GPL-3.0-or-later؛ فایل LICENSE و نام سازندگان اصلی حفظ شده‌اند.
تغییرات: نام و شناسه برنامه، حداقل اندروید 7، ترجمه دری منابع متنی پیش‌فرض و فارسی، رنگ فیروزه‌ای و نشان موقت KS، تنظیم پیش‌فرض نشان، گردش کار ساخت APK.
سیستم تماس، رمزنگاری، QR، مجوزها و شبکه دست‌نخورده است. پیام متنی پیاده نشده است.
ساخت در Android Studio: پوشه پروژه را باز کنید، JDK 17 و Android SDK 34 را نصب کنید، Gradle Sync و سپس googleDebug را Build کنید.
یا فرمان bash gradlew :app:assembleGoogleDebug را اجرا کنید.
در GitHub Actions پس از بارگذاری فایل‌های پروژه (از جمله .github و gradle)، گردش کار Build KS Chat APK را اجرا کنید و Artifact را بگیرید.
خروجی مورد انتظار: app/build/outputs/apk/google/debug/app-google-debug.apk
این پروژه در محیط تهیه فایل فقط به صورت ایستا بررسی شده است؛ ساخت APK و آزمایش روی گوشی انجام نشده. برای انتشار عمومی امضای اختصاصی و رعایت مجوز GPL ضروری است.
