package com.example.myapp.ui.models

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.R
import com.example.myapp.domain.Make
import dagger.hilt.android.lifecycle.withCreationCallback

@Composable
fun ModelsScreen(make: Make) {
  val owner = LocalViewModelStoreOwner.current
  val extras = (owner as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras
    ?: CreationExtras.Empty
  val viewModel: ModelsViewModel = viewModel(
    extras = extras.withCreationCallback<ModelsViewModel.Factory> { it.create(make) },
  )
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  ModelsContent(
    makeName = make.name,
    state = state,
    years = viewModel.years,
    onYearSelected = viewModel::selectYear,
    onRetry = viewModel::retry,
    onFavoriteChange = viewModel::setFavorite,
  )
}

@Composable
private fun ModelsContent(
  makeName: String,
  state: ModelsUiState,
  years: IntProgression,
  onYearSelected: (Int) -> Unit,
  onRetry: () -> Unit,
  onFavoriteChange: (Int, Boolean) -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    Column(Modifier.padding(16.dp)) {
      Text(
        text = stringResource(R.string.models_for_make, makeName),
        style = MaterialTheme.typography.headlineSmall,
      )
      YearDropdown(state.year, years, onYearSelected)
      if (state.isLoading) LinearProgressIndicator()
      if (state.refreshFailed) {
        Text(stringResource(R.string.models_refresh_error), color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
      }
      if (state.favoriteFailed) {
        Text(stringResource(R.string.model_favorite_error), color = MaterialTheme.colorScheme.error)
      }
      if (state.items.isEmpty() && !state.isLoading && !state.refreshFailed) {
        Text(stringResource(R.string.no_models))
      }
    }

    LazyColumn(Modifier.weight(1f)) {
      items(state.items, key = { it.id }) { model ->
        val isFavorite = model.id in state.favoriteModelIds
        ListItem(
          headlineContent = { Text(model.name) },
          trailingContent = {
            IconToggleButton(
              checked = isFavorite,
              onCheckedChange = { onFavoriteChange(model.id, it) },
            ) {
              Icon(
                painter = painterResource(
                  if (isFavorite) android.R.drawable.btn_star_big_on
                  else android.R.drawable.btn_star_big_off,
                ),
                contentDescription = stringResource(R.string.favorite_model, model.name),
              )
            }
          },
        )
      }
    }
  }
}

@Composable
private fun YearDropdown(year: Int, years: IntProgression, onYearSelected: (Int) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  Box {
    OutlinedButton(onClick = { expanded = true }) {
      Text(stringResource(R.string.model_year, year))
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.heightIn(max = 320.dp),
    ) {
      for (option in years) {
        DropdownMenuItem(
          text = { Text(option.toString()) },
          onClick = {
            expanded = false
            onYearSelected(option)
          },
        )
      }
    }
  }
}
