package io.github.zeenith09.garage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import io.github.zeenith09.garage.ui.theme.MyAppTheme
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent {
      MyAppTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          MainNavigation(onMakeSelected = ::logMakeSelected)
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
