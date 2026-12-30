package com.timesup.app.di

import android.content.Context

/**
 * Manual dependency injection container scoped to the application lifecycle.
 * Repositories, engines, and sound feedback managers are wired here in Tasks 4 and 7.
 */
class AppContainer(
    @Suppress("unused")
    private val context: Context,
)
