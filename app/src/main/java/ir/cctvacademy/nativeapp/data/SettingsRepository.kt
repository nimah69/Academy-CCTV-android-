package ir.cctvacademy.nativeapp.data
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
private val Context.academySettings by preferencesDataStore(name = "academy_settings")
class SettingsRepository(private val context: Context) {
 private val darkKey = booleanPreferencesKey("dark_mode")
 val darkMode: Flow<Boolean> = context.academySettings.data.map { it[darkKey] ?: false }
 suspend fun setDarkMode(enabled: Boolean) { context.academySettings.edit { it[darkKey] = enabled } }
}
