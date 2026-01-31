@echo off
echo Membersihkan Gradle Cache dan Rebuild Project...
echo.

echo [1/4] Menghapus build folders...
if exist .gradle rmdir /s /q .gradle
if exist build rmdir /s /q build
if exist app\build rmdir /s /q app\build

echo [2/4] Menghapus Gradle cache global...
if exist "%USERPROFILE%\.gradle\caches" rmdir /s /q "%USERPROFILE%\.gradle\caches"

echo [3/4] Membersihkan project...
call gradlew clean

echo [4/4] Sync dependencies...
call gradlew --refresh-dependencies

echo.
echo ========================================
echo Selesai! Sekarang buka Android Studio dan:
echo 1. File -^> Invalidate Caches / Restart
echo 2. Pilih "Invalidate and Restart"
echo 3. Setelah restart, klik Sync Project
echo ========================================
pause
