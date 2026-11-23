package app.kupe.ui.trips.create

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.TripVisibility
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import app.kupe.ui.trips.TripValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val NAME_MAX = 255
private const val DESCRIPTION_MAX = 1000

data class CreateTripState(
    val name: String = "",
    val description: String = "",
    val visibility: TripVisibility = TripVisibility.Private,
    val isLoading: Boolean = false,
    val showErrors: Boolean = false,
    val createdTripId: String? = null,
    @StringRes val errorRes: Int? = null,
)

class CreateTripViewModel(private val trips: TripsRepository) : ViewModel() {

    private val _state = MutableStateFlow(CreateTripState())
    val state: StateFlow<CreateTripState> = _state.asStateFlow()

    fun onNameChange(value: String) = _state.update { it.copy(name = value.take(NAME_MAX), errorRes = null) }
    fun onDescriptionChange(value: String) = _state.update { it.copy(description = value.take(DESCRIPTION_MAX), errorRes = null) }
    fun onVisibilityChange(value: TripVisibility) = _state.update { it.copy(visibility = value, errorRes = null) }

    fun createTrip() {
        val current = _state.value
        if (current.isLoading || current.createdTripId != null) return
        _state.update { it.copy(showErrors = true) }
        if (TripValidators.tripName(current.name) != null) return
        if (TripValidators.tripDescription(current.description) != null) return

        _state.update { it.copy(isLoading = true, errorRes = null) }
        viewModelScope.launch {
            trips.createTrip(current.name, current.description, current.visibility).fold(
                onSuccess = { trip -> _state.update { it.copy(isLoading = false, createdTripId = trip.id) } },
                onFailure = { e -> _state.update { it.copy(isLoading = false, errorRes = e.toMessageRes()) } },
            )
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { CreateTripViewModel(container.tripsRepository) }
        }
    }
}