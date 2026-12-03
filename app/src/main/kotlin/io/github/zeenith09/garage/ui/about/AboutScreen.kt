package io.github.zeenith09.garage.ui.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.zeenith09.garage.R
import io.github.zeenith09.garage.ui.common.GarageScreenTitle
import io.github.zeenith09.garage.ui.common.staggeredEnter
import io.github.zeenith09.garage.ui.theme.LocalGarageColors

@Composable
fun AboutScreen() {
  val colors = LocalGarageColors.current
  Column(
    Modifier
      .fillMaxSize()
      .background(colors.surface)
      .verticalScroll(rememberScrollState()),
  ) {
    GarageScreenTitle(
      kicker = stringResource(R.string.kicker_about),
      title = stringResource(R.string.title_about),
      accentTitle = stringResource(R.string.title_about_accent),
    )
    Text(
      text = stringResource(R.string.about_intro),
      style = MaterialTheme.typography.bodyLarge,
      color = colors.muted,
      modifier = Modifier.padding(horizontal = 20.dp),
    )
    Column(
      Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AboutCard(0, stringResource(R.string.about_reference_title), stringResource(R.string.about_reference_body))
      AboutCard(1, stringResource(R.string.about_organize_title), stringResource(R.string.about_organize_body))
      AboutCard(2, stringResource(R.string.about_useful_title), stringResource(R.string.about_useful_body))
    }
    Text(
      text = stringResource(R.string.about_footer) + " · " + stringResource(R.string.version),
      style = MaterialTheme.typography.labelSmall,
      color = colors.muted,
      modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
    )
  }
}

@Composable
private fun AboutCard(index: Int, title: String, body: String) {
  val colors = LocalGarageColors.current
  Column(
    Modifier
      .fillMaxWidth()
      .staggeredEnter(index)
      .clip(RoundedCornerShape(16.dp))
      .background(colors.card)
      .padding(18.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.ink)
    Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.muted)
  }
}
