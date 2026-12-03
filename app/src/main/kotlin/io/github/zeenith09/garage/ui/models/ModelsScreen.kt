package io.github.zeenith09.garage.ui.models

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.zeenith09.garage.R
import io.github.zeenith09.garage.domain.FavoriteModelKey
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.domain.VehicleModel
import io.github.zeenith09.garage.ui.common.GarageFavoriteToggle
import io.github.zeenith09.garage.ui.common.GarageMessage
import io.github.zeenith09.garage.ui.common.GarageScreenTitle
import io.github.zeenith09.garage.ui.common.lazyScrollbar
import io.github.zeenith09.garage.ui.common.shimmer
import io.github.zeenith09.garage.ui.common.staggeredEnter
import io.github.zeenith09.garage.ui.theme.LocalGarageColors

@Composable
fun ModelsScreen(make: Make) {
  val viewModel: ModelsViewModel = hiltViewModel<ModelsViewModel, ModelsViewModel.Factory> {
    it.create(make)
  }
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
  onFavoriteChange: (VehicleModel, Boolean) -> Unit,
) {
  val colors = LocalGarageColors.current
  val rowShape = RoundedCornerShape(16.dp)
  Column(Modifier.fillMaxSize().background(colors.surface)) {
    GarageScreenTitle(
      kicker = stringResource(R.string.kicker_models),
      title = makeName.split(" ").take(2).joinToString(" "),
    )
    Text(
      text = stringResource(R.string.models_intro),
      style = MaterialTheme.typography.bodyMedium,
      color = colors.muted,
      modifier = Modifier.padding(horizontal = 20.dp),
    )
    Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
      YearDropdown(state.year, years, onYearSelected)
    }

    if (state.refreshFailed) {
      GarageMessage(
        text = stringResource(R.string.models_refresh_error),
        actionLabel = stringResource(R.string.retry),
        onAction = onRetry,
      )
    }
    if (state.favoriteFailed) {
      GarageMessage(stringResource(R.string.model_favorite_error))
    }

    val listState = rememberLazyListState()
    when {
      state.isLoading && state.items.isEmpty() -> ModelSkeleton(rowShape)
      state.items.isEmpty() && !state.refreshFailed -> GarageMessage(
        stringResource(R.string.no_models_for_year, state.year),
      )
      else -> LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().lazyScrollbar(listState, colors.muted),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        itemsIndexed(state.items, key = { _, model -> model.id }) { index, model ->
          val isFavorite = FavoriteModelKey(model.id, model.year) in state.favoriteModelKeys
          Row(
            Modifier
              .fillMaxWidth()
              .height(94.dp)
              .staggeredEnter(index)
              .clip(rowShape)
              .background(colors.card)
              .padding(start = 18.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(Modifier.weight(1f)) {
              Text(
                text = "%02d".format(index + 1),
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = model.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.ink,
              )
            }
            GarageFavoriteToggle(
              checked = isFavorite,
              contentDescription = stringResource(R.string.favorite_model, model.name),
              onCheckedChange = { onFavoriteChange(model, it) },
            )
          }
        }
      }
    }
  }
}

// Placeholder rows that match the model card size while the year loads.
@Composable
private fun ModelSkeleton(shape: RoundedCornerShape) {
  LazyColumn(
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(6) {
      Box(
        Modifier
          .fillMaxWidth()
          .height(94.dp)
          .clip(shape)
          .shimmer(),
      )
    }
  }
}

@Composable
private fun YearDropdown(year: Int, years: IntProgression, onYearSelected: (Int) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  val colors = LocalGarageColors.current
  Box {
    OutlinedButton(onClick = { expanded = true }) {
      Text(
        text = "${stringResource(R.string.models_year_picker)}  $year",
        color = colors.ink,
        fontWeight = FontWeight.SemiBold,
      )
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
