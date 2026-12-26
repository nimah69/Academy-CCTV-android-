package ir.cctvacademy.nativeapp.data
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
private val Context.academySettings by preferencesDataStore(name = "academy_settings")
class SettingsRepository(private val context: Context) {
 private val darkKey = booleanPreferencesKey("dark_mode")
 val darkMode: Flow<Boolean> = context.academySettings.data.map { it[darkKey] ?: true }
<<<<<<< HEAD
=======
 private val shortcutsKey = stringSetPreferencesKey("home_shortcuts")
 /** Home shortcut ids chosen by the user; null until the user edits them. */
 val homeShortcuts: Flow<Set<String>?> = context.academySettings.data.map { it[shortcutsKey] }
 suspend fun setHomeShortcuts(ids: Set<String>) { context.academySettings.edit { it[shortcutsKey] = ids } }
>>>>>>> da93047 (Redesign theme, fonts, navigation and home screen)
 suspend fun setDarkMode(enabled: Boolean) { context.academySettings.edit { it[darkKey] = enabled } }
}