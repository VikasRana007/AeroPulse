package com.vikas.create

import com.vikas.create.contract.CreateWatchlistReducer
import com.vikas.create.contract.CreateWatchlistUiEffect
import com.vikas.create.contract.CreateWatchlistUiIntent
import com.vikas.create.contract.CreateWatchlistUiState
import com.vikas.domain.model.Priority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateWatchlistReducerTest {

    private val reducer = CreateWatchlistReducer()

    @Test
    fun reduce_shortTitleChanged_setsTitleErrorAndFormInvalid() {
        val initialState = CreateWatchlistUiState()
        val result = reducer.reduce(initialState, CreateWatchlistUiIntent.TitleChanged("AB"))

        assertEquals("AB", result.state.title)
        assertNotNull(result.state.titleError)
        assertFalse(result.state.isFormValid)
    }

    @Test
    fun reduce_validTitleAndDateChanged_setsFormValidTrue() {
        val initialState = CreateWatchlistUiState()
        val futureMs = System.currentTimeMillis() + (48 * 60 * 60 * 1000)

        val resultTitle = reducer.reduce(initialState, CreateWatchlistUiIntent.TitleChanged("Artemis III"))
        assertNull(resultTitle.state.titleError)

        val resultDate = reducer.reduce(resultTitle.state, CreateWatchlistUiIntent.DateSelected(futureMs))
        assertNull(resultDate.state.dateError)
        assertTrue(resultDate.state.isFormValid)
    }

    @Test
    fun reduce_saveClicked_whenFormInvalid_emitsSnackbarEffect() {
        val invalidState = CreateWatchlistUiState(isFormValid = false)
        val result = reducer.reduce(invalidState, CreateWatchlistUiIntent.SaveClicked)

        assertFalse(result.state.isSaving)
        assertTrue(result.effect is CreateWatchlistUiEffect.ShowSnackBar)
    }

    @Test
    fun reduce_saveClicked_whenFormValid_setsIsSavingTrue() {
        val validState = CreateWatchlistUiState(isFormValid = true)
        val result = reducer.reduce(validState, CreateWatchlistUiIntent.SaveClicked)

        assertTrue(result.state.isSaving)
        assertNull(result.effect)
    }

    @Test
    fun reduce_prioritySelected_updatesPriorityInState() {
        val initialState = CreateWatchlistUiState(priority = Priority.MEDIUM)
        val result = reducer.reduce(initialState, CreateWatchlistUiIntent.PrioritySelected(Priority.HIGH))

        assertEquals(Priority.HIGH, result.state.priority)
    }

    @Test
    fun reduce_backClicked_emitsNavigateBackEffect() {
        val initialState = CreateWatchlistUiState()
        val result = reducer.reduce(initialState, CreateWatchlistUiIntent.BackClicked)

        assertTrue(result.effect is CreateWatchlistUiEffect.NavigateBack)
    }
}
