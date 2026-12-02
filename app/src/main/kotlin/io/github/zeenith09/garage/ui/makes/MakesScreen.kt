package io.github.zeenith09.garage.ui.makes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.zeenith09.garage.R
import io.github.zeenith09.garage.domain.Make


@Composable
fun MakesScreen(
  onMakeClick: (Make) -> Unit,
  viewModel: MakesViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  MakesContent(state, viewModel::updateQuery, viewModel::refresh, onMakeClick, viewModel::setFavorite)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MakesContent(
  state: MakesUiState,
  onQueryChange: (String) -> Unit,
  onRefresh: () -> Unit,
  onMakeClick: (Make) -> Unit,
  onFavoriteChange: (Make, Boolean) -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val rowShape = RoundedCornerShape(16.dp)
  Column(Modifier.fillMaxSize().background(colors.surface)) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = Color(0xFF15191E),
      contentColor = Color(0xFFF5F7FA),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = stringResource(R.string.app_name),
          color = Color(0xFFF5B875),
          style = MaterialTheme.typography.labelLarge,
        )
        Text(
          text = stringResource(R.string.makes),
          style = MaterialTheme.typography.displaySmall,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.semantics { heading() },
        )
      }
    }

    OutlinedTextField(
      value = state.query,
      onValueChange = onQueryChange,
      label = { Text(stringResource(R.string.search_makes)) },
      singleLine = true,
      shape = rowShape,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
    )

    when (state.error) {
      MakesError.REFRESH -> {
        Text(
          text = stringResource(R.string.makes_refresh_error),
          color = MaterialTheme.colorScheme.error,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
        Button(onClick = onRefresh, modifier = Modifier.padding(horizontal = 16.dp)) {
          Text(stringResource(R.string.retry))
        }
      }
      MakesError.FAVORITE -> Text(
        text = stringResource(R.string.make_favorite_error),
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(horizontal = 16.dp),
      )
      null -> Unit
    }

    PullToRefreshBox(
      isRefreshing = state.isLoading,
      onRefresh = onRefresh,
      modifier = Modifier.weight(1f).fillMaxWidth(),
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(state.items, key = { it.id }) { make ->
          val isFavorite = make.id in state.favoriteMakeIds
          ListItem(
            headlineContent = { Text(make.name, fontWeight = FontWeight.SemiBold) },
            modifier = Modifier.clip(rowShape).clickable { onMakeClick(make) },
            colors = ListItemDefaults.colors(containerColor = colors.surfaceContainer),
            trailingContent = {
              IconToggleButton(
                checked = isFavorite,
                onCheckedChange = { onFavoriteChange(make, it) },
              ) {
                Icon(
                  painter = painterResource(
                    if (isFavorite) android.R.drawable.btn_star_big_on
                    else android.R.drawable.btn_star_big_off,
                  ),
                  contentDescription = stringResource(R.string.favorite_make, make.name),
                )
              }
            },
          )
        }
      }
      if (state.items.isEmpty() && !state.isLoading && state.error != MakesError.REFRESH) {
        Box(Modifier.align(Alignment.Center).padding(16.dp)) {
          Text(stringResource(
            if (state.query.isBlank()) R.string.no_makes else R.string.no_matching_makes,
          ))
        }
      }
    }
  }
}
