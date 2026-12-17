package app.kupe.ui.trips.create

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.trips.form.TripFormState
import app.kupe.ui.trips.form.TripFormViewModel

class CreateTripViewModel(
    trips: TripsRepository,
) : TripFormViewModel(trips, tripId = null, initialState = TripFormState()) {

    init { reloadOccupiedDates() }

    override suspend fun persist(form: TripFormState): Result<String> =
        trips.createTrip(
            name = form.name,
            description = form.description,
            visibility = form.visibility,
            destinations = form.destinations.map { it.toRequest() }.ifEmpty { null },
        ).map { it.id }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { CreateTripViewModel(container.tripsRepository) }
        }
    }
}
