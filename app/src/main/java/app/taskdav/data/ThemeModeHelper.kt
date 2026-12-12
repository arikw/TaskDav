package app.taskdav.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/** Light / dark choice for the app, independent of the phone's own setting. */
enum class ThemeModePreference(val id: String, val nightMode: Int) {
    SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES),
    ;

    companion object {
        fun fromId(id: String?): ThemeModePreference =
            entries.find { it.id == id } ?: SYSTEM
    }
}

/**
 * Stored in SharedPreferences (not DataStore) so it can be read synchronously
 * in [android.app.Application.onCreate], before the first Activity draws.
 * Applied through [AppCompatDelegate.setDefaultNightMode], so the Activity's
 * configuration (and therefore isSystemInDarkTheme(), the window background
 * and the status-bar icon colors) all follow the choice.
 */
object ThemeModeHelper {
    fun applyStored(context: Context) {
        AppCompatDelegate.setDefaultNightMode(current(context).nightMode)
    }

    fun current(context: Context): ThemeModePreference {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_MODE, ThemeModePreference.SYSTEM.id)
        return ThemeModePreference.fromId(id)
    }

    fun set(context: Context, preference: ThemeModePreference) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MODE, preference.id)
            .apply()
        AppCompatDelegate.setDefaultNightMode(preference.nightMode)
    }

    private const val PREFS = "taskdav_theme_mode"
    private const val KEY_MODE = "mode"
}
