package io.github.zeenith09.garage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.zeenith09.garage.ui.theme.GaragePalette
import io.github.zeenith09.garage.ui.theme.MyAppTheme
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent {
      var palette by rememberSaveable { mutableStateOf(GaragePalette.NAVY) }
      var darkTheme by rememberSaveable { mutableStateOf(false) }
      MyAppTheme(palette = palette, darkTheme = darkTheme) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          MainNavigation(
            palette = palette,
            darkTheme = darkTheme,
            onPaletteChange = { palette = it },
            onDarkThemeChange = { darkTheme = it },
            onMakeSelected = ::logMakeSelected,
          )
        }
      }
    }
  }

  private fun logMakeSelected(makeId: Int) {
    if (BuildConfig.FIREBASE_CONFIGURED) {
      val parameters = Bundle().apply { putLong("make_id", makeId.toLong()) }
      FirebaseAnalytics.getInstance(this).logEvent("make_selected", parameters)
    }
  }
}
