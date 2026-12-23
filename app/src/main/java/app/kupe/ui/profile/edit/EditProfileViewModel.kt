package app.kupe.ui.profile.edit

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.Country
import app.kupe.data.remote.EditProfileRequest
import app.kupe.data.remote.Language
import app.kupe.data.repository.GeoRepository
import app.kupe.data.repository.UsersRepository
import app.kupe.di.AppContainer
import app.kupe.ui.auth.AuthValidators
import app.kupe.ui.auth.MAX_BIO_LENGTH
import app.kupe.ui.auth.MAX_LANGUAGES
import app.kupe.ui.auth.MAX_TRAVEL_INTERESTS
import app.kupe.ui.common.toMessageRes
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileState(
    val loading: Boolean = true,
    val loaded: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val username: String = "",
    val bio: String = "",
    val country: Country? = null,
    val travelStyleCode: String? = null,
    val languages: List<Language> = emptyList(),
    val travelInterestCodes: Set<String> = emptySet(),
    @StringRes val usernameErrorRes: Int? = null,
    @StringRes val errorRes: Int? = null,
)

class EditProfileViewModel(
    private val users: UsersRepository,
    private val geo: GeoRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, errorRes = null) }
        viewModelScope.launch {
            val infoRequest = async { users.profileInfo() }
            val countriesRequest = async { geo.countries() }
            val languagesRequest = async { geo.languages() }
            val info = infoRequest.await()
            val countries = countriesRequest.await()
            val languages = languagesRequest.await()
            val error = info.exceptionOrNull() ?: countries.exceptionOrNull() ?: languages.exceptionOrNull()
            if (error != null) {
                _state.update { it.copy(loading = false, errorRes = error.toMessageRes()) }
                return@launch
            }
            val profile = info.getOrThrow()
            val byCode = languages.getOrThrow().associateBy { it.code }
            _state.value = EditProfileState(
                loading = false,
                loaded = true,
                username = profile.username,
                bio = profile.bio.orEmpty(),
                country = countries.getOrThrow().firstOrNull { it.iso2 == profile.countryCode },
                travelStyleCode = profile.travelStyleCode,
                languages = profile.languagesCodes.mapNotNull { byCode[it] },
                travelInterestCodes = profile.travelInterestsCodes.toSet(),
            )
        }
    }

    private fun edit(change: (EditProfileState) -> EditProfileState) =
        _state.update { if (it.saving) it else change(it).copy(errorRes = null) }

    fun onUsernameChange(value: String) = edit { it.copy(username = value, usernameErrorRes = null) }
    fun onBioChange(value: String) = edit { it.copy(bio = value.take(MAX_BIO_LENGTH)) }
    fun selectCountry(country: Country?) = edit { it.copy(country = country) }
    fun selectTravelStyle(code: String) = edit { it.copy(travelStyleCode = code) }

    fun toggleTravelInterest(code: String) = edit {
        when {
            code in it.travelInterestCodes -> it.copy(travelInterestCodes = it.travelInterestCodes - code)
            it.travelInterestCodes.size >= MAX_TRAVEL_INTERESTS -> it
            else -> it.copy(travelInterestCodes = it.travelInterestCodes + code)
        }
    }

    fun addLanguage(language: Language) = edit {
        if (it.languages.size >= MAX_LANGUAGES || it.languages.any { l -> l.id == language.id }) it
        else it.copy(languages = it.languages + language)
    }

    fun removeLanguage(language: Language) = edit { it.copy(languages = it.languages.filter { l -> l.id != language.id }) }

    fun moveLanguage(from: Int, to: Int) = edit {
        if (from !in it.languages.indices || to !in it.languages.indices) it
        else it.copy(languages = it.languages.toMutableList().apply { add(to, removeAt(from)) })
    }

    fun save() {
        val form = _state.value
        if (!form.loaded || form.saving) return
        val usernameError = AuthValidators.username(form.username)
        if (usernameError != null) {
            _state.update { it.copy(usernameErrorRes = usernameError) }
            return
        }
        _state.update { it.copy(saving = true, errorRes = null) }
        viewModelScope.launch {
            val request = EditProfileRequest(
                username = form.username,
                bio = form.bio.trim(),
                countryId = form.country?.id,
                travelStyleCode = form.travelStyleCode,
                languageIds = form.languages.map { it.id },
                travelInterestCodes = form.travelInterestCodes.toList(),
            )
            users.editProfile(request).fold(
                onSuccess = { _state.update { it.copy(saved = true) } },
                onFailure = { e -> _state.update { it.copy(saving = false, errorRes = e.toMessageRes()) } },
            )
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { EditProfileViewModel(container.usersRepository, container.geoRepository) }
        }
    }
}
