package app.kupe.ui.trips.list

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.TripSummaryResponse
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TripsState(
    val trips: List<TripSummaryResponse>? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    @StringRes val errorRes: Int? = null,
)

class TripsViewModel(private val trips: TripsRepository) : ViewModel() {

    private val _state = MutableStateFlow(TripsState())
    val state: StateFlow<TripsState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            trips.tripDeleted.collect { id ->
                _state.update { s -> s.copy(trips = s.trips?.filterNot { it.id.equals(id, ignoreCase = true) }) }
            }
        }
    }

    fun refresh(fromPull: Boolean = false) {
        if (loadJob?.isActive == true) return
        val hasData = _state.value.trips != null
        _state.update { it.copy(isLoading = !hasData, isRefreshing = hasData && fromPull, errorRes = null) }
        loadJob = viewModelScope.launch {
            trips.listTrips().fold(
                onSuccess = { list ->
                    _state.update {
                        it.copy(
                            trips = list,
                            isLoading = false,
                            isRefreshing = false,
                        )
                    }
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, errorRes = e.toMessageRes()) }
                },
            )
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { TripsViewModel(container.tripsRepository) }
        }
    }
}