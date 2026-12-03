package io.github.zeenith09.garage.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.zeenith09.garage.data.repository.VehicleRepository
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.domain.VehicleModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
  val makes: List<Make> = emptyList(),
  val models: List<VehicleModel> = emptyList(),
  val isLoading: Boolean = true,
  val removalFailed: Boolean = false,
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
  private val repository: VehicleRepository,
) : ViewModel() {
  private val removalFailed = MutableStateFlow(false)

  val uiState: StateFlow<FavoritesUiState> = combine(
    repository.observeFavoriteMakes(),
    repository.observeFavoriteModels(),
    removalFailed,
  ) { makes, models, failed ->
    FavoritesUiState(makes = makes, models = models, isLoading = false, removalFailed = failed)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

  fun removeMake(id: Int) {
    viewModelScope.launch {
      removalFailed.value = repository.setMakeFavorite(id, isFavorite = false).isFailure
    }
  }

  fun removeModel(id: Int, year: Int?) {
    viewModelScope.launch {
      removalFailed.value = repository.setModelFavorite(id, year, isFavorite = false).isFailure
    }
  }
}
