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
 private val shortcutsKey = stringSetPreferencesKey("home_shortcuts")
 /** Home shortcut ids chosen by the user; null until the user edits them. */
 val homeShortcuts: Flow<Set<String>?> = context.academySettings.data.map { it[shortcutsKey] }
 suspend fun setHomeShortcuts(ids: Set<String>) { context.academySettings.edit { it[shortcutsKey] = ids } }
 private val pictureDeleteKey = booleanPreferencesKey("picture_delete_button")
 val pictureDeleteButton: Flow<Boolean> = context.academySettings.data.map { it[pictureDeleteKey] ?: true }
 suspend fun setPictureDeleteButton(shown: Boolean) { context.academySettings.edit { it[pictureDeleteKey] = shown } }
 suspend fun setDarkMode(enabled: Boolean) { context.academySettings.edit { it[darkKey] = enabled } }
}