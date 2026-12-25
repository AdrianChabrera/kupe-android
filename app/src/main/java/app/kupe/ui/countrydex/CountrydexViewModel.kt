package app.kupe.ui.countrydex

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.CountrydexEntry
import app.kupe.data.repository.UsersRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class CountrydexState(
    val entries: List<CountrydexEntry>? = null,
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
)

class CountrydexViewModel(private val users: UsersRepository) : ViewModel() {

    private val _state = MutableStateFlow(CountrydexState())
    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    fun refresh() {
        if (loadJob?.isActive == true) return
        _state.update { it.copy(isLoading = it.entries == null, errorRes = null) }
        loadJob = viewModelScope.launch {
            val result = users.countrydex(Locale.getDefault().language)
            _state.update { current ->
                current.copy(
                    entries = result.getOrNull()?.sortedBy { it.dexNumber } ?: current.entries,
                    isLoading = false,
                    errorRes = result.exceptionOrNull()?.toMessageRes(),
                )
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { CountrydexViewModel(container.usersRepository) }
        }
    }
}
