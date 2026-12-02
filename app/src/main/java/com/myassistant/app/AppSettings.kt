package com.myassistant.app

import android.content.Context

enum class ConfirmationMode {
    ALWAYS, SENSITIVE_ONLY, NEVER
}

object AppSettings {
    private const val PREFS = "my_assistant_settings"
    private const val KEY_CONFIRMATION = "confirmation_mode"

    fun getConfirmationMode(context: Context): ConfirmationMode {
        val value = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_CONFIRMATION, ConfirmationMode.SENSITIVE_ONLY.name)
        return runCatching { ConfirmationMode.valueOf(value ?: "") }
            .getOrDefault(ConfirmationMode.SENSITIVE_ONLY)
    }

    fun setConfirmationMode(context: Context, mode: ConfirmationMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CONFIRMATION, mode.name)
            .apply()
    }
}
