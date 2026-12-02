package io.github.zeenith09.garage.ui.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.zeenith09.garage.BuildConfig
import io.github.zeenith09.garage.R

@Composable
fun FavoritesScreen(viewModel: FavoritesViewModel = hiltViewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  FavoritesContent(state, viewModel::removeMake, viewModel::removeModel)
}

@Composable
private fun FavoritesContent(
  state: FavoritesUiState,
  onRemoveMake: (Int) -> Unit,
  onRemoveModel: (Int) -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    Text(
      text = stringResource(R.string.favorites),
      style = MaterialTheme.typography.headlineSmall,
      modifier = Modifier.padding(16.dp),
    )
    if (BuildConfig.DEBUG && BuildConfig.FIREBASE_CONFIGURED) {
      Button(
        onClick = { error("Garage debug test crash") },
        modifier = Modifier.padding(horizontal = 16.dp),
      ) {
        Text(stringResource(R.string.test_crash))
      }
    }
    if (state.removalFailed) {
      Text(
        text = stringResource(R.string.favorite_remove_error),
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(horizontal = 16.dp),
      )
    }

    when {
      state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
      state.makes.isEmpty() && state.models.isEmpty() -> Text(
        text = stringResource(R.string.no_favorites),
        modifier = Modifier.padding(horizontal = 16.dp),
      )
      else -> LazyColumn(Modifier.weight(1f)) {
        if (state.makes.isNotEmpty()) {
          item { FavoritesSectionTitle(stringResource(R.string.makes)) }
          items(state.makes, key = { "make-${it.id}" }) { make ->
            FavoriteRow(make.name, onRemove = { onRemoveMake(make.id) })
          }
        }
        if (state.models.isNotEmpty()) {
          item { FavoritesSectionTitle(stringResource(R.string.models)) }
          items(state.models, key = { "model-${it.id}" }) { model ->
            FavoriteRow(model.name, onRemove = { onRemoveModel(model.id) })
          }
        }
      }
    }
  }
}

@Composable
private fun FavoritesSectionTitle(title: String) {
  Text(title, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun FavoriteRow(name: String, onRemove: () -> Unit) {
  ListItem(
    headlineContent = { Text(name) },
    trailingContent = {
      IconButton(onClick = onRemove) {
        Icon(
          painter = painterResource(android.R.drawable.btn_star_big_on),
          contentDescription = stringResource(R.string.remove_favorite, name),
        )
      }
    },
  )
}
