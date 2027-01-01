package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.example.R
import com.example.data.model.VoiceTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Always-running AccessibilityService that intercepts HyperOS TV remote Search/Voice keys
 * globally and redirects them to Google Voice Search or Google Assistant.
 * Does not inspect screen content (canRetrieveWindowContent=false).
 */
class HyperOsKeyMapperService : AccessibilityService() {

  override fun onServiceConnected() {
    super.onServiceConnected()
    _isRunning.value = true
  }

  override fun onUnbind(intent: Intent?): Boolean {
    _isRunning.value = false
    return super.onUnbind(intent)
  }

  override fun onDestroy() {
    _isRunning.value = false
    super.onDestroy()
  }

  override fun onInterrupt() {
    // No ongoing speech/feedback to interrupt
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    // Kept intentionally empty — service exists solely to filter hardware remote key events
  }

  override fun onKeyEvent(event: KeyEvent): Boolean {
    val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val enabled = prefs.getBoolean(KEY_ENABLED, true)
    if (!enabled) return false

    val extraKeyCode = prefs.getInt(KEY_EXTRA_KEYCODE, 0)
    val matchesPrimaryKey =
      event.keyCode == KeyEvent.KEYCODE_SEARCH ||
        event.keyCode == KeyEvent.KEYCODE_VOICE_ASSIST ||
        event.keyCode == KeyEvent.KEYCODE_ASSIST
    val matchesExtraKey = extraKeyCode != 0 && event.keyCode == extraKeyCode

    if (!matchesPrimaryKey && !matchesExtraKey) {
      return false
    }

    if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) {
      val target = VoiceTarget.fromId(prefs.getString(KEY_VOICE_TARGET, VoiceTarget.GOOGLE_VOICE.id))
      launchGoogleVoice(target)
    }
    return true
  }

  private fun launchGoogleVoice(target: VoiceTarget) {
    val prompt = getString(R.string.voice_prompt)
    val recognizeIntent =
      Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
      }
    val candidates =
      when (target) {
        VoiceTarget.GOOGLE_ASSISTANT ->
          listOf(Intent(Intent.ACTION_ASSIST), Intent(Intent.ACTION_VOICE_COMMAND), recognizeIntent)
        VoiceTarget.GOOGLE_VOICE,
        VoiceTarget.IN_APP_VOICE ->
          listOf(Intent(Intent.ACTION_VOICE_COMMAND), Intent(Intent.ACTION_ASSIST), recognizeIntent)
      }
    for (candidate in candidates) {
      val started =
        runCatching {
          startActivity(candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
          .isSuccess
      if (started) return
    }
  }

  companion object {
    const val PREFS_NAME = "hyperos_key_mapper_prefs"
    const val KEY_ENABLED = "remote_search_voice_enabled"
    const val KEY_VOICE_TARGET = "voice_target"
    const val KEY_EXTRA_KEYCODE = "extra_remap_keycode"

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    fun syncConfig(
      context: Context,
      enabled: Boolean,
      target: VoiceTarget,
      extraKeyCode: Int,
    ) {
      context
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_ENABLED, enabled)
        .putString(KEY_VOICE_TARGET, target.id)
        .putInt(KEY_EXTRA_KEYCODE, extraKeyCode)
        .apply()
    }
  }
}
