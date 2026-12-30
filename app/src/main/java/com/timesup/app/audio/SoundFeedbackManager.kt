package com.timesup.app.audio

interface SoundFeedbackManager {
    fun onGuessed()
    fun onPassed()
    fun onCountdownTick()
    fun onTimeUp()
    fun onRoundComplete()
    fun onVictory()
    fun setEnabled(enabled: Boolean)
    fun release()
}

class NoOpSoundFeedbackManager : SoundFeedbackManager {
    override fun onGuessed() = Unit
    override fun onPassed() = Unit
    override fun onCountdownTick() = Unit
    override fun onTimeUp() = Unit
    override fun onRoundComplete() = Unit
    override fun onVictory() = Unit
    override fun setEnabled(enabled: Boolean) = Unit
    override fun release() = Unit
}
