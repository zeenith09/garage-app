package io.github.zeenith09.garage.ui.makes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.zeenith09.garage.R
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.ui.common.GarageFavoriteToggle
import io.github.zeenith09.garage.ui.common.GarageIndexStamp
import io.github.zeenith09.garage.ui.common.GarageMessage
import io.github.zeenith09.garage.ui.common.GarageScreenTitle
import io.github.zeenith09.garage.ui.common.GarageSearchField
import io.github.zeenith09.garage.ui.common.GarageSectionRule
import io.github.zeenith09.garage.ui.common.lazyScrollbar
import io.github.zeenith09.garage.ui.common.staggeredEnter
import io.github.zeenith09.garage.ui.theme.LocalGarageColors

@Composable
fun MakesScreen(
  onMakeClick: (Make) -> Unit,
  viewModel: MakesViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  MakesContent(state, viewModel::updateQuery, viewModel::selectLetter, viewModel::refresh, onMakeClick, viewModel::setFavorite)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MakesContent(
  state: MakesUiState,
  onQueryChange: (String) -> Unit,
  onLetterSelect: (Char?) -> Unit,
  onRefresh: () -> Unit,
  onMakeClick: (Make) -> Unit,
  onFavoriteChange: (Make, Boolean) -> Unit,
) {
  val colors = LocalGarageColors.current
  val rowShape = RoundedCornerShape(12.dp)
  Column(Modifier.fillMaxSize().background(colors.surface)) {
    GarageScreenTitle(
      kicker = stringResource(R.string.kicker_makes),
      title = stringResource(R.string.title_makes),
      accentTitle = stringResource(R.string.title_makes_accent),
      accentSeparator = stringResource(R.string.title_makes_separator),
    )
    GarageSearchField(
      value = state.query,
      onValueChange = onQueryChange,
      placeholder = stringResource(R.string.search_makes),
    )
    GarageIndexStamp(stringResource(R.string.makes_count, state.items.size))
    GarageSectionRule(
      left = stringResource(R.string.all_manufacturers),
      right = stringResource(R.string.sort_az),
    )

    LetterRail(selected = state.selectedLetter, onSelect = onLetterSelect)

    when (state.error) {
      MakesError.REFRESH -> GarageMessage(
        text = stringResource(R.string.makes_refresh_error),
        actionLabel = stringResource(R.string.retry),
        onAction = onRefresh,
      )
      MakesError.FAVORITE -> GarageMessage(stringResource(R.string.make_favorite_error))
      null -> Unit
    }

    val listState = rememberLazyListState()
    PullToRefreshBox(
      isRefreshing = state.isLoading,
      onRefresh = onRefresh,
      modifier = Modifier.weight(1f).fillMaxWidth(),
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().lazyScrollbar(listState, colors.muted),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        itemsIndexed(state.items, key = { _, make -> make.id }) { index, make ->
          val isFavorite = make.id in state.favoriteMakeIds
          Row(
            Modifier
              .fillMaxWidth()
              .heightIn(min = 69.dp)
              .staggeredEnter(index)
              .clip(rowShape)
              .background(colors.card)
              .clickable { onMakeClick(make) }
              .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "%02d".format(index + 1),
              style = MaterialTheme.typography.labelSmall,
              color = colors.muted,
            )
            Spacer(Modifier.width(14.dp))
            Text(
              text = make.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = colors.ink,
              modifier = Modifier.weight(1f),
            )
            GarageFavoriteToggle(
              checked = isFavorite,
              contentDescription = stringResource(R.string.favorite_make, make.name),
              onCheckedChange = { onFavoriteChange(make, it) },
            )
          }
        }
      }
      if (state.items.isEmpty() && !state.isLoading && state.error != MakesError.REFRESH) {
        GarageMessage(
          stringResource(
            if (state.query.isBlank()) R.string.no_makes else R.string.no_matching_makes,
          ),
        )
      }
    }
  }
}

// "All", then "#" for non-letter names, then A-Z. Tapping the selected chip clears the filter.
@Composable
private fun LetterRail(selected: Char?, onSelect: (Char?) -> Unit) {
  LazyRow(
    contentPadding = PaddingValues(horizontal = 20.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.padding(bottom = 8.dp),
  ) {
    item {
      LetterChip(label = stringResource(R.string.letter_all), selected = selected == null) { onSelect(null) }
    }
    items(listOf('#') + ('A'..'Z').toList()) { letter ->
      LetterChip(label = letter.toString(), selected = selected == letter) {
        onSelect(if (selected == letter) null else letter)
      }
    }
  }
}

@Composable
private fun LetterChip(label: String, selected: Boolean, onClick: () -> Unit) {
  val colors = LocalGarageColors.current
  Box(
    Modifier
      .size(34.dp)
      .clip(RoundedCornerShape(50))
      .background(if (selected) colors.accent else colors.surface2)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) colors.accentInk else colors.ink,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
    )
  }
}
