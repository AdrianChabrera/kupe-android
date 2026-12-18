package app.kupe.ui.trips.edit

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.Place
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.data.remote.TripVisibility
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import app.kupe.ui.trips.form.DraftDestination
import app.kupe.ui.trips.form.TripFormState
import app.kupe.ui.trips.form.TripFormViewModel
import app.kupe.utils.parseIsoDateUtc
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class EditTripViewModel(
    private val tripId: String,
    trips: TripsRepository,
) : TripFormViewModel(trips, tripId, TripFormState(isLoading = true)) {

    private var originalDestinations: List<DraftDestination> = emptyList()

    private val language: String get() = Locale.getDefault().language

    init { load() }

    override fun load() {
        mutableState.update { it.copy(isLoading = true, loadErrorRes = null) }
        viewModelScope.launch {
            val (tripResult, occupiedResult) = coroutineScope {
                val trip = async { trips.trip(tripId, language) }
                val occupied = async { trips.occupiedDates() }
                trip.await() to occupied.await()
            }
            tripResult
                .onSuccess { trip ->
                    val drafts = trip.destinations
                        .map { it.toDraft() }
                        .sortedWith(DRAFT_ORDER)
                    originalDestinations = drafts
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            name = trip.name,
                            description = trip.description.orEmpty(),
                            visibility = trip.visibility ?: TripVisibility.Private,
                            destinations = drafts,
                            otherRanges = occupiedResult.getOrNull()?.otherTripsRanges().orEmpty(),
                        )
                    }
                }
                .onFailure { e -> mutableState.update { it.copy(isLoading = false, loadErrorRes = e.toMessageRes()) } }
        }
    }

    override suspend fun persist(form: TripFormState): Result<String> {
        val destinations = if (form.destinations != originalDestinations) {
            form.destinations.map { it.toRequest() }
        } else null

        return trips.editTrip(tripId, form.name, form.description, form.visibility, destinations, language)
            .map { tripId }
    }

    fun onDeleteClick() {
        val s = mutableState.value
        if (s.isLoading || s.loadErrorRes != null || s.isBusy || s.isDeleted) return
        mutableState.update { it.copy(showDeleteConfirm = true, errorRes = null) }
    }

    fun onDeleteDismiss() {
        if (mutableState.value.isDeleting) return
        mutableState.update { it.copy(showDeleteConfirm = false) }
    }

    fun confirmDelete() {
        val s = mutableState.value
        if (s.isBusy || s.isDeleted) return
        mutableState.update { it.copy(isDeleting = true, errorRes = null) }
        viewModelScope.launch {
            trips.deleteTrip(tripId)
                .onSuccess {
                    mutableState.update { it.copy(isDeleting = false, showDeleteConfirm = false, isDeleted = true) }
                }
                .onFailure { e ->
                    mutableState.update {
                        it.copy(isDeleting = false, showDeleteConfirm = false, errorRes = e.toMessageRes())
                    }
                }
        }
    }

    private fun TripDestinationResponse.toDraft() = DraftDestination(
        key = id,
        destinationId = id,
        place = Place(
            id = placeId,
            translatedName = placeName,
            countryIso2 = placeCountryCode,
            lat = placeLat,
            lon = placeLon,
        ),
        startDate = parseIsoDateUtc(startDate) ?: 0L,
        endDate = parseIsoDateUtc(endDate) ?: 0L,
    )

    companion object {
        fun factory(container: AppContainer, tripId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { EditTripViewModel(tripId, container.tripsRepository) }
        }
    }
}
