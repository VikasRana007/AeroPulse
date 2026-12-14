package com.vikas.domain.validator

sealed interface ValidationResult {
    data object Success : ValidationResult
    data class Error(val message: String) : ValidationResult
}

object WatchlistFormValidator {

    fun validateTitle(title: String): ValidationResult {
        val trimmed = title.trim()
        return when {
            trimmed.isBlank() -> ValidationResult.Error("Title cannot be empty")
            trimmed.length < 3 -> ValidationResult.Error("Title must be at least 3 characters")
            trimmed.length > 50 -> ValidationResult.Error("Title cannot exceed 50 characters")
            else -> ValidationResult.Success
        }
    }

    fun validateTargetDate(timestampEpochMs: Long?): ValidationResult {
        if (timestampEpochMs == null) return ValidationResult.Error("Please select a target launch date")
        val todayMs = System.currentTimeMillis() - (24 * 60 * 60 * 1000)
        return if (timestampEpochMs < todayMs) {
            ValidationResult.Error("Target date cannot be in the past")
        } else {
            ValidationResult.Success
        }
    }

    fun validateNotes(notes: String): ValidationResult {
        return if (notes.length > 250) {
            ValidationResult.Error("Notes cannot exceed 250 characters")
        } else {
            ValidationResult.Success
        }
    }
}
