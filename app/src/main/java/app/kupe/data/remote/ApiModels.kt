package app.kupe.data.remote

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.jsonPrimitive
import java.util.Locale

@Serializable
data class RegisterRequest(val email: String, val password: String) {
    override fun toString() = "RegisterRequest(email=$email)"
}

@Serializable
data class LoginRequest(val email: String, val password: String) {
    override fun toString() = "LoginRequest(email=$email)"
}

@Serializable
data class CompleteRegistrationRequest(
    val registrationToken: String,
    val username: String,
    val bio: String? = null,
    val countryId: String? = null,
    val languageIds: List<String>? = null,
    val travelStyleCode: String? = null,
    val travelInterestCodes: List<String>? = null,
) {
    override fun toString() = "CompleteRegistrationRequest(username=$username)"
}

@Serializable
data class ExternalLoginRequest(val token: String) {
    override fun toString() = "ExternalLoginRequest"
}

@Serializable
data class RefreshTokenRequest(val userId: String, val refreshToken: String) {
    override fun toString() = "RefreshTokenRequest(userId=$userId)"
}

@Serializable
data class TokenResponse(val accessToken: String, val refreshToken: String) {
    override fun toString() = "TokenResponse"
}

@Serializable
data class RegistrationTokenResponse(
    val registrationToken: String,
    val expiresAt: String,
    val email: String,
    val provider: String? = null,
) {
    override fun toString() = "RegistrationTokenResponse(email=$email)"
}

@Serializable
enum class ExternalAuthStatus { Authenticated, RegistrationRequired }

@Serializable
data class ExternalAuthResponse(
    val status: ExternalAuthStatus,
    val tokens: TokenResponse? = null,
    val registration: RegistrationTokenResponse? = null,
)

@Serializable
data class Country(val id: String, val iso2: String, val name: String) {
    fun displayName(locale: Locale): String =
        runCatching {
            Locale.Builder().setRegion(iso2.uppercase(Locale.ROOT)).build().getDisplayCountry(locale)
        }.getOrNull()
            ?.takeIf { it.isNotBlank() && !it.equals(iso2, ignoreCase = true) }
            ?: name
}
@Serializable
data class Language(val id: String, val code: String, val name: String? = null) {
        fun displayName(locale: Locale): String =
        runCatching { Locale.forLanguageTag(code).getDisplayLanguage(locale) }.getOrNull()
            ?.takeIf { it.isNotBlank() && !it.equals(code, ignoreCase = true) }
            ?.replaceFirstChar { it.titlecase(locale) }
            ?: name?.takeIf { it.isNotBlank() }
            ?: code
}

@Serializable
data class TravelStyle(val code: String)

@Serializable
enum class TripVisibility { Public, Private }

@Serializable
data class TripResponse(
    val id: String,
    val name: String,
    val description: String? = null,
    val visibility: TripVisibility? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class Place(
    val id: String,
    val translatedName: String,
    val countryIso2: String,
    val lat: Double,
    val lon: Double,
) {
    fun countryName(locale: Locale): String =
        runCatching {
            Locale.Builder().setRegion(countryIso2.uppercase(Locale.ROOT)).build().getDisplayCountry(locale)
        }.getOrNull()
            ?.takeIf { it.isNotBlank() && !it.equals(countryIso2, ignoreCase = true) }
            ?: countryIso2.uppercase(Locale.ROOT)

    fun displayLabel(locale: Locale): String = "$translatedName, ${countryName(locale)}"
}

@Serializable
data class TripDestinationResponse(
    val id: String,
    val tripId: String,
    val placeId: String,
    val startDate: String,
    val endDate: String,
    val placeName: String = "",
    val placeCountryName: String = "",
    val placeCountryCode: String = "",
    val placeLat: Double,
    val placeLon: Double,
) {
    fun countryName(locale: Locale): String =
        runCatching {
            Locale.Builder().setRegion(placeCountryCode.uppercase(Locale.ROOT)).build().getDisplayCountry(locale)
        }.getOrNull()
            ?.takeIf { it.isNotBlank() && !it.equals(placeCountryCode, ignoreCase = true) }
            ?: placeCountryName.ifBlank { placeCountryCode.uppercase(Locale.ROOT) }
}

@Serializable(with = DestinationStatusSerializer::class)
enum class DestinationStatus { VISITED, UPCOMING }

object DestinationStatusSerializer : KSerializer<DestinationStatus> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("DestinationStatus", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): DestinationStatus {
        val raw = (decoder as? JsonDecoder)?.decodeJsonElement()?.jsonPrimitive?.content
            ?: decoder.decodeString()
        return if (raw.equals("Upcoming", ignoreCase = true)) DestinationStatus.UPCOMING
        else DestinationStatus.VISITED
    }

    override fun serialize(encoder: Encoder, value: DestinationStatus) = encoder.encodeString(value.name)
}

@Serializable
data class VisitedDestinationResponse(
    val placeId: String,
    val name: String,
    val countryCode: String,
    val lat: Double,
    val lon: Double,
    val status: DestinationStatus,
)

@Serializable
data class DestinationVisitResponse(
    val destinationId: String,
    val tripId: String,
    val tripName: String,
    val startDate: String,
    val endDate: String,
    val status: DestinationStatus,
)

@Serializable
data class TripDetailResponse(
    val id: String,
    val name: String,
    val description: String? = null,
    val visibility: TripVisibility? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val destinations: List<TripDestinationResponse> = emptyList(),
)

@Serializable
data class TripSummaryResponse(
    val id: String,
    val name: String,
    val visibility: TripVisibility? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val destinationsCount: Int = 0,
    val countryCodes: List<String>? = null,
    val daysCount: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class AddDestinationRequest(
    val placeId: String,
    val startDate: String,
    val endDate: String,
)

@Serializable
data class TripDestinationRequest(
    val destinationId: String? = null,
    val placeId: String,
    val startDate: String,
    val endDate: String,
)

@Serializable
data class TripRequest(
    val name: String,
    val description: String? = null,
    val visibility: TripVisibility? = null,
    val destinations: List<TripDestinationRequest>? = null,
)

@Serializable
data class OccupiedDatesResponse(
    val tripId: String,
    val startDate: String,
    val endDate: String,
)

@Serializable
data class ProfileInfoResponse(
    val username: String,
    val bio: String? = null,
    val memberSince: String,
    val countryCode: String? = null,
    val travelStyleCode: String? = null,
    val languagesCodes: List<String> = emptyList(),
    val travelInterestsCodes: List<String> = emptyList(),
)

@Serializable
data class EditProfileRequest(
    val username: String,
    val bio: String,
    val countryId: String?,
    val travelStyleCode: String?,
    val languageIds: List<String>,
    val travelInterestCodes: List<String>,
)

@Serializable
data class ProfileStatsResponse(
    val numberOfTrips: Int,
    val numberOfCountries: Int,
    val totalTravelDays: Int,
    val percentageOfWorldExplored: Double,
)

@Serializable
data class CountrydexEntry(
    val dexNumber: Int,
    val countryId: String,
    val iso2: String,
    val name: String,
    val capital: String? = null,
    val continent: String? = null,
    val population: Long? = null,
    val currencyCode: String? = null,
    val visited: Boolean,
)

object ErrorCodes {
    const val COUNTRY_NOT_FOUND = "COUNTRY_NOT_FOUND"
    const val EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS"
    const val EXTERNAL_EMAIL_CONFLICT = "EXTERNAL_EMAIL_CONFLICT"
    const val EXTERNAL_EMAIL_NOT_VERIFIED = "EXTERNAL_EMAIL_NOT_VERIFIED"
    const val EXTERNAL_IDENTITY_ALREADY_LINKED = "EXTERNAL_IDENTITY_ALREADY_LINKED"
    const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
    const val INVALID_EXTERNAL_TOKEN = "INVALID_EXTERNAL_TOKEN"
    const val INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN"
    const val INVALID_REGISTRATION_TOKEN = "INVALID_REGISTRATION_TOKEN"
    const val LANGUAGE_NOT_FOUND = "LANGUAGE_NOT_FOUND"
    const val UNSUPPORTED_EXTERNAL_PROVIDER = "UNSUPPORTED_EXTERNAL_PROVIDER"
    const val USERNAME_ALREADY_EXISTS = "USERNAME_ALREADY_EXISTS"
    const val TRAVEL_STYLE_NOT_FOUND = "TRAVEL_STYLE_NOT_FOUND"
    const val TRAVEL_INTEREST_NOT_FOUND = "TRAVEL_INTEREST_NOT_FOUND"
    const val INVALID_DESTINATION_DATES = "INVALID_DESTINATION_DATES"
    const val DESTINATION_DATES_OVERLAP = "DESTINATION_DATES_OVERLAP"
    const val DUPLICATED_DESTINATIONS_IN_REQUEST = "DUPLICATED_DESTINATIONS_IN_REQUEST"


    val ALL = setOf(
        COUNTRY_NOT_FOUND, EMAIL_ALREADY_EXISTS, EXTERNAL_EMAIL_CONFLICT, EXTERNAL_EMAIL_NOT_VERIFIED,
        EXTERNAL_IDENTITY_ALREADY_LINKED, INVALID_CREDENTIALS, INVALID_EXTERNAL_TOKEN, INVALID_REFRESH_TOKEN,
        INVALID_REGISTRATION_TOKEN, LANGUAGE_NOT_FOUND, UNSUPPORTED_EXTERNAL_PROVIDER, USERNAME_ALREADY_EXISTS,
        TRAVEL_STYLE_NOT_FOUND, TRAVEL_INTEREST_NOT_FOUND, INVALID_DESTINATION_DATES, DESTINATION_DATES_OVERLAP,
        DUPLICATED_DESTINATIONS_IN_REQUEST,
    )
}
