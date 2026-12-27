package uk.org.retallack.claymodeler

import android.content.Context

/**
 * Persistent user settings that must survive app restarts.
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var symmetryEnabled: Boolean
        get() = prefs.getBoolean(KEY_SYMMETRY_ENABLED, DEFAULT_SYMMETRY_ENABLED)
        set(value) {
            prefs.edit().putBoolean(KEY_SYMMETRY_ENABLED, value).apply()
        }

    companion object {
        const val PREFS_NAME = "clay_settings"
        const val KEY_SYMMETRY_ENABLED = "symmetry_enabled"
        const val DEFAULT_SYMMETRY_ENABLED = true
    }
}
