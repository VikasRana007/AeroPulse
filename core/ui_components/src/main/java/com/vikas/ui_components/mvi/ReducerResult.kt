package com.vikas.ui_components.mvi

data class ReduceResult<State, Effect>(
    val state: State,
    val effect: Effect? = null
)