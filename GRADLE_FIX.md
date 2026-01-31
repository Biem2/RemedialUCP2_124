# Gradle Build Fix - Langkah-langkah

## Masalah yang Diperbaiki

### 1. Plugin Configuration Error
**Masalah:** KSP dan Hilt plugins dideklarasikan langsung di app module dengan version number, menyebabkan konflik dengan Gradle plugin management.

**Solusi:**
- Pindahkan deklarasi plugin ke **root build.gradle.kts** dengan `apply false`
- Hapus version number dari **app/build.gradle.kts**

### 2. KSP Version Mismatch ⚠️
**Masalah:** KSP version 2.1.0 tidak kompatibel dengan Kotlin 2.0.21

**Solusi:** Update KSP ke versi yang sesuai: `2.0.21-1.0.28`

### File yang Diubah:

#### `build.gradle.kts` (root)
```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false  // ✅ FIXED VERSION
    id("com.google.dagger.hilt.android") version "2.51.1" apply false
}
```

#### `app/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")                    // ✅ Version dihapus
    id("com.google.dagger.hilt.android")             // ✅ Version dihapus
}
```

---

## ⚠️ PENTING: Bersihkan Cache Terlebih Dahulu

Sebelum sync, jalankan script pembersihan cache:

### Windows (RECOMMENDED):
```bash
# Jalankan script otomatis
clean-gradle.bat
```

### Manual:
```bash
cd "d:/KULIAH/Semester 5/remedialucp2_124"

# Hapus folder build
rmdir /s /q .gradle
rmdir /s /q build
rmdir /s /q app\build

# Hapus Gradle cache global
rmdir /s /q "%USERPROFILE%\.gradle\caches"
```

---

## Cara Sync Gradle di Android Studio

### Opsi 1: Sync via UI (RECOMMENDED)
1. Buka Android Studio
2. Klik **File** → **Sync Project with Gradle Files**
3. Atau klik ikon **Sync** (🔄) di toolbar
4. Tunggu proses sync selesai

### Opsi 2: Rebuild Project
1. Klik **Build** → **Clean Project**
2. Tunggu selesai
3. Klik **Build** → **Rebuild Project**

### Opsi 3: Invalidate Caches (jika masih error)
1. Klik **File** → **Invalidate Caches / Restart**
2. Pilih **Invalidate and Restart**
3. Tunggu Android Studio restart
4. Sync ulang project

---

## Jika Masih Ada Error

### Error: "Gradle's dependency cache may be corrupt"

**Solusi:**
```bash
# Hapus cache Gradle
cd "d:/KULIAH/Semester 5/remedialucp2_124"
./gradlew clean --refresh-dependencies
```

### Error: "JAVA_HOME is not set"

**Solusi:**
1. Install Java JDK 11 atau 17
2. Set environment variable:
   - Windows: `JAVA_HOME = C:\Program Files\Java\jdk-17`
   - Tambahkan ke PATH: `%JAVA_HOME%\bin`
3. Restart Android Studio

---

## Verifikasi Build Berhasil

Setelah sync berhasil, Anda akan melihat:
- ✅ "BUILD SUCCESSFUL" di Build Output
- ✅ Tidak ada error merah di Build tab
- ✅ Semua file Kotlin bisa di-compile tanpa error

---

## Status Implementasi

✅ **Database Layer** - Semua entity, DAO, dan database sudah dibuat
✅ **Repository Layer** - Validation, audit logging, transaction management
✅ **ViewModel Layer** - BookViewModel dan CategoryViewModel
✅ **UI Layer** - BookListScreen dan CategoryManagementScreen
✅ **Dependency Injection** - Hilt setup lengkap
✅ **Navigation** - NavGraph dengan routes
✅ **Build Configuration** - Plugin configuration fixed

**Next:** Sync Gradle di Android Studio untuk compile project!
