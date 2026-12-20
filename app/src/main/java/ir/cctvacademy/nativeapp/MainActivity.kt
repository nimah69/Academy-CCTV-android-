package ir.cctvacademy.nativeapp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.room.Room
import ir.cctvacademy.nativeapp.data.*
import ir.cctvacademy.nativeapp.ui.*
class MainActivity:ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  val db=Room.databaseBuilder(applicationContext,AcademyDatabase::class.java,"cctv-academy.db").addMigrations(AcademyDatabase.MIGRATION_1_2, AcademyDatabase.MIGRATION_2_3).build()
  val repo=AcademyRepository(db.academyDao())
  val settings=SettingsRepository(applicationContext)
  setContent {
   val dark by settings.darkMode.collectAsState(initial=false)
   AcademyTheme(dark) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { AcademyApp(repo,settings,dark) }
   }
  }
 }
}