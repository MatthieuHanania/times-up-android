package com.timesup.app.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.timesup.app.audio.NoOpSoundFeedbackManager
import com.timesup.app.audio.SoundFeedbackManager
import com.timesup.app.data.AssetWordBankRepository
import com.timesup.app.data.DataStoreGamePreferencesRepository
import com.timesup.app.data.GamePreferencesRepository
import com.timesup.app.data.WordBankRepository
import com.timesup.app.data.timesUpDataStore
import com.timesup.app.domain.engine.GameEngine
import com.timesup.app.domain.engine.WordSelector
import com.timesup.app.ui.GameViewModel

/**
 * Manual dependency injection container scoped to the application lifecycle.
 * Task 7 replaces [NoOpSoundFeedbackManager] with AndroidSoundFeedbackManager.
 */
class AppContainer(
    private val context: Context,
) {
    val wordBankRepository: WordBankRepository by lazy {
        AssetWordBankRepository(context = context)
    }

    val preferencesRepository: GamePreferencesRepository by lazy {
        DataStoreGamePreferencesRepository(dataStore = context.timesUpDataStore)
    }

    val gameEngine: GameEngine = GameEngine()

    val wordSelector: WordSelector = WordSelector()

    val soundFeedbackManager: SoundFeedbackManager by lazy {
        NoOpSoundFeedbackManager()
    }

    fun gameViewModelFactory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(GameViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return GameViewModel(
                wordBankRepository = wordBankRepository,
                preferencesRepository = preferencesRepository,
                gameEngine = gameEngine,
                wordSelector = wordSelector,
                soundFeedbackManager = soundFeedbackManager,
            ) as T
        }
    }
}
