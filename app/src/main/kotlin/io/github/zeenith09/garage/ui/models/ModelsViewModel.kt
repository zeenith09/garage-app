package io.github.zeenith09.garage.ui.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.zeenith09.garage.data.repository.VehicleRepository
import io.github.zeenith09.garage.domain.FavoriteModelKey
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.domain.VehicleModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ModelsUiState(
  val year: Int,
  val items: List<VehicleModel> = emptyList(),
  val isLoading: Boolean = true,
  val refreshFailed: Boolean = false,
  val favoriteFailed: Boolean = false,
  val favoriteModelKeys: Set<FavoriteModelKey> = emptySet(),
)

private data class ModelsRequest(
  val year: Int,
  val isLoading: Boolean = true,
  val failed: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = ModelsViewModel.Factory::class)
class ModelsViewModel @AssistedInject constructor(
  private val repository: VehicleRepository,
  @Assisted private val make: Make,
) : ViewModel() {
  @AssistedFactory
  interface Factory {
    fun create(make: Make): ModelsViewModel
  }

  private val currentYear = Calendar.getInstance().get(Calendar.YEAR)
  val years = currentYear downTo 1996

  private val request = MutableStateFlow(ModelsRequest(currentYear))
  private val favoriteFailed = MutableStateFlow(false)
  private var refreshJob: Job? = null

  private val models = request.map { it.year }.distinctUntilChanged().flatMapLatest { year ->
    repository.observeModels(make.id, year)
      .map { items -> year to items }
      .onStart { emit(year to emptyList()) }
  }

  val uiState: StateFlow<ModelsUiState> = combine(
    request, models, repository.observeFavoriteModelKeys(), favoriteFailed,
  ) { currentRequest, (cachedYear, items), favoriteKeys, failedFavorite ->
    ModelsUiState(
      year = currentRequest.year,
      items = if (currentRequest.year == cachedYear) items else emptyList(),
      isLoading = currentRequest.isLoading,
      refreshFailed = currentRequest.failed,
      favoriteFailed = failedFavorite,
      favoriteModelKeys = favoriteKeys,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ModelsUiState(currentYear))

  init {
    fetch(currentYear)
  }

  fun selectYear(year: Int) {
    if (year in years && year != request.value.year) fetch(year)
  }

  fun retry() {
    if (refreshJob?.isActive != true) fetch(request.value.year)
  }

  fun setFavorite(model: VehicleModel, isFavorite: Boolean) {
    viewModelScope.launch {
      favoriteFailed.value = repository.setModelFavorite(model.id, model.year, isFavorite).isFailure
    }
  }

  private fun fetch(year: Int) {
    refreshJob?.cancel()
    request.value = ModelsRequest(year)
    refreshJob = viewModelScope.launch {
      val result = repository.refreshModels(make, year)
      ensureActive()
      request.value = ModelsRequest(year, isLoading = false, failed = result.isFailure)
    }
  }
}
