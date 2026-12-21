package app.kupe.ui.profile

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.ProfileInfoResponse
import app.kupe.data.remote.ProfileStatsResponse
import app.kupe.data.repository.UsersRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val info: ProfileInfoResponse? = null,
    val stats: ProfileStatsResponse? = null,
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
)

class ProfileViewModel(private val users: UsersRepository) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun refresh() {
        if (loadJob?.isActive == true) return
        val hasData = _state.value.info != null && _state.value.stats != null
        _state.update { it.copy(isLoading = !hasData, errorRes = null) }
        loadJob = viewModelScope.launch {
            val infoRequest = async { users.profileInfo() }
            val statsRequest = async { users.profileStats() }
            val info = infoRequest.await()
            val stats = statsRequest.await()
            val error = info.exceptionOrNull() ?: stats.exceptionOrNull()
            _state.update {
                it.copy(
                    info = info.getOrNull() ?: it.info,
                    stats = stats.getOrNull() ?: it.stats,
                    isLoading = false,
                    errorRes = error?.toMessageRes(),
                )
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileViewModel(container.usersRepository) }
        }
    }
}
