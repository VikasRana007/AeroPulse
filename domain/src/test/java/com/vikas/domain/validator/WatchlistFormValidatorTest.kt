package com.vikas.domain.validator

import org.junit.Assert.assertTrue
import org.junit.Test

class WatchlistFormValidatorTest {

    @Test
    fun validateTitle_emptyTitle_returnsError() {
        val result = WatchlistFormValidator.validateTitle("   ")
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun validateTitle_shortTitle_returnsError() {
        val result = WatchlistFormValidator.validateTitle("AB")
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun validateTitle_validTitle_returnsSuccess() {
        val result = WatchlistFormValidator.validateTitle("Artemis III Moon Landing")
        assertTrue(result is ValidationResult.Success)
    }

    @Test
    fun validateTargetDate_pastDate_returnsError() {
        val pastMs = System.currentTimeMillis() - (48 * 60 * 60 * 1000)
        val result = WatchlistFormValidator.validateTargetDate(pastMs)
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun validateTargetDate_futureDate_returnsSuccess() {
        val futureMs = System.currentTimeMillis() + (48 * 60 * 60 * 1000)
        val result = WatchlistFormValidator.validateTargetDate(futureMs)
        assertTrue(result is ValidationResult.Success)
    }
}
