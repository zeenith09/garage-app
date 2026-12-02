package io.github.zeenith09.garage.ui.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.zeenith09.garage.data.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class MakesProbeViewModel @Inject constructor(
  private val repository: VehicleRepository,
) : ViewModel() {
  init {
    viewModelScope.launch {
      val before = repository.observeMakes().first().size
      Log.d(TAG, "Room before refresh: $before makes")

      val refresh = repository.refreshMakes()
      refresh.fold(
        onSuccess = { Log.d(TAG, "vPIC refresh succeeded and Room upsert completed") },
        onFailure = { Log.d(TAG, "vPIC refresh failed: ${it.javaClass.simpleName}") },
      )

      val after = repository.observeMakes().first().size
      Log.d(TAG, "Room after refresh: $after makes")
    }
  }

  private companion object {
    const val TAG = "GarageMakesProbe"
  }
}
