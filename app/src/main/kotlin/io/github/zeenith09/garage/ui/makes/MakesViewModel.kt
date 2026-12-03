package io.github.zeenith09.garage.ui.makes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.zeenith09.garage.data.repository.VehicleRepository
import io.github.zeenith09.garage.domain.Make
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MakesUiState(
  val items: List<Make> = emptyList(),
  val query: String = "",
  val isLoading: Boolean = true,
  val error: MakesError? = null,
  val favoriteMakeIds: Set<Int> = emptySet(),
  val selectedLetter: Char? = null,
)

enum class MakesError { REFRESH, FAVORITE }

// "#" catches names that don't start with A-Z, such as digits or symbols.
private fun Make.inRailSection(section: Char): Boolean {
  val first = name.firstOrNull()?.uppercaseChar()
  val isAZ = first != null && first in 'A'..'Z'
  return if (section == '#') !isAZ else first == section
}

private enum class RefreshStatus { LOADING, IDLE, FAILED }

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class MakesViewModel @Inject constructor(
  private val repository: VehicleRepository,
) : ViewModel() {
  private val query = MutableStateFlow("")
  private val refreshStatus = MutableStateFlow(RefreshStatus.LOADING)
  private val favoriteFailed = MutableStateFlow(false)
  private val letter = MutableStateFlow<Char?>(null)
  private var refreshJob: Job? = null

  private val makes = query
    .debounce(300)
    .onStart { emit(query.value) }
    .distinctUntilChanged()
    .flatMapLatest { search ->
      if (search.isBlank()) repository.observeMakes() else repository.searchMakes(search.trim())
    }

  // Filters the already-searched list by the first letter of each make name.
  private val lettered = combine(makes, letter) { items, selected ->
    if (selected == null) items else items.filter { it.inRailSection(selected) }
  }

  val uiState: StateFlow<MakesUiState> = combine(
    lettered, query, refreshStatus, favoriteFailed, repository.observeFavoriteMakeIds(),
  ) { items, currentQuery, status, failedFavorite, favoriteIds ->
    MakesUiState(
      items = items,
      selectedLetter = letter.value,
      query = currentQuery,
      isLoading = status == RefreshStatus.LOADING,
      error = when {
        status == RefreshStatus.FAILED -> MakesError.REFRESH
        failedFavorite -> MakesError.FAVORITE
        else -> null
      },
      favoriteMakeIds = favoriteIds,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MakesUiState())

  init {
    refresh()
  }

  fun updateQuery(value: String) {
    query.value = value
  }

  fun selectLetter(value: Char?) {
    letter.value = value
  }

  fun refresh() {
    if (refreshJob?.isActive == true) return
    refreshStatus.value = RefreshStatus.LOADING
    refreshJob = viewModelScope.launch {
      refreshStatus.value = if (repository.refreshMakes().isSuccess) {
        RefreshStatus.IDLE
      } else {
        RefreshStatus.FAILED
      }
    }
  }

  fun setFavorite(make: Make, isFavorite: Boolean) {
    viewModelScope.launch {
      favoriteFailed.value = repository.setMakeFavorite(make.id, isFavorite).isFailure
    }
  }
}
