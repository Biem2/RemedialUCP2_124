package com.example.remedialucp2_124.utils

/**
 * Result wrapper for validation operations
 */
sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}

/**
 * Utility class for input validation
 */
object ValidationUtils {
    
    /**
     * Validate ISBN format (ISBN-10 or ISBN-13)
     */
    fun validateIsbn(isbn: String): ValidationResult {
        val cleanIsbn = isbn.replace("-", "").replace(" ", "")
        
        return when {
            cleanIsbn.isEmpty() -> ValidationResult.Error("ISBN tidak boleh kosong")
            cleanIsbn.length == 10 -> validateIsbn10(cleanIsbn)
            cleanIsbn.length == 13 -> validateIsbn13(cleanIsbn)
            else -> ValidationResult.Error("ISBN harus 10 atau 13 digit")
        }
    }
    
    private fun validateIsbn10(isbn: String): ValidationResult {
        if (!isbn.all { it.isDigit() || it == 'X' }) {
            return ValidationResult.Error("ISBN-10 hanya boleh berisi angka atau X")
        }
        return ValidationResult.Success
    }
    
    private fun validateIsbn13(isbn: String): ValidationResult {
        if (!isbn.all { it.isDigit() }) {
            return ValidationResult.Error("ISBN-13 hanya boleh berisi angka")
        }
        return ValidationResult.Success
    }
    
    /**
     * Validate book title
     */
    fun validateTitle(title: String): ValidationResult {
        return when {
            title.isBlank() -> ValidationResult.Error("Judul buku tidak boleh kosong")
            title.length < 2 -> ValidationResult.Error("Judul buku minimal 2 karakter")
            title.length > 500 -> ValidationResult.Error("Judul buku maksimal 500 karakter")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Validate publisher name
     */
    fun validatePublisher(publisher: String): ValidationResult {
        return when {
            publisher.isBlank() -> ValidationResult.Error("Penerbit tidak boleh kosong")
            publisher.length < 2 -> ValidationResult.Error("Nama penerbit minimal 2 karakter")
            publisher.length > 200 -> ValidationResult.Error("Nama penerbit maksimal 200 karakter")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Validate publication year
     */
    fun validatePublicationYear(year: Int): ValidationResult {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return when {
            year < 1000 -> ValidationResult.Error("Tahun publikasi tidak valid")
            year > currentYear + 1 -> ValidationResult.Error("Tahun publikasi tidak boleh lebih dari tahun depan")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Validate author name
     */
    fun validateAuthorName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult.Error("Nama pengarang tidak boleh kosong")
            name.length < 2 -> ValidationResult.Error("Nama pengarang minimal 2 karakter")
            name.length > 200 -> ValidationResult.Error("Nama pengarang maksimal 200 karakter")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Validate category name
     */
    fun validateCategoryName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult.Error("Nama kategori tidak boleh kosong")
            name.length < 2 -> ValidationResult.Error("Nama kategori minimal 2 karakter")
            name.length > 100 -> ValidationResult.Error("Nama kategori maksimal 100 karakter")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Validate book copy code
     */
    fun validateCopyCode(code: String): ValidationResult {
        return when {
            code.isBlank() -> ValidationResult.Error("Kode buku tidak boleh kosong")
            code.length < 3 -> ValidationResult.Error("Kode buku minimal 3 karakter")
            code.length > 50 -> ValidationResult.Error("Kode buku maksimal 50 karakter")
            !code.matches(Regex("^[A-Z0-9-]+$")) -> ValidationResult.Error("Kode buku hanya boleh berisi huruf kapital, angka, dan tanda hubung")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Validate description length
     */
    fun validateDescription(description: String, maxLength: Int = 2000): ValidationResult {
        return when {
            description.length > maxLength -> ValidationResult.Error("Deskripsi maksimal $maxLength karakter")
            else -> ValidationResult.Success
        }
    }
    
    /**
     * Validate positive number
     */
    fun validatePositiveNumber(value: Int, fieldName: String): ValidationResult {
        return when {
            value <= 0 -> ValidationResult.Error("$fieldName harus lebih dari 0")
            else -> ValidationResult.Success
        }
    }
}
