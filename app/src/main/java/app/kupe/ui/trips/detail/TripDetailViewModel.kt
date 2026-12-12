package app.kupe.ui.trips.detail

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.data.remote.TripDetailResponse
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class TripDetailState(
    val trip: TripDetailResponse? = null,
    val destinations: List<TripDestinationResponse> = emptyList(),
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
)

class TripDetailViewModel(
    private val tripId: String,
    private val trips: TripsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(TripDetailState())
    val state: StateFlow<TripDetailState> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun refresh() {
        if (loadJob?.isActive == true) return
        val hasData = _state.value.trip != null
        _state.update { it.copy(isLoading = !hasData, errorRes = null) }
        loadJob = viewModelScope.launch {
            trips.trip(tripId, Locale.getDefault().language).fold(
                onSuccess = { trip ->
                    _state.update {
                        it.copy(
                            trip = trip,
                            destinations = trip.destinations.sortedBy { d -> d.startDate },
                            isLoading = false,
                        )
                    }
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, errorRes = e.toMessageRes()) }
                },
            )
        }
    }

    companion object {
        fun factory(container: AppContainer, tripId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { TripDetailViewModel(tripId, container.tripsRepository) }
        }
    }
}
