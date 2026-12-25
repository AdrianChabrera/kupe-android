package app.kupe.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApi {
    @POST("api/auth/register/start")
    suspend fun startRegistration(@Body body: RegisterRequest): RegistrationTokenResponse

    @POST("api/auth/register/complete")
    suspend fun completeRegistration(@Body body: CompleteRegistrationRequest): TokenResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("api/auth/external/{provider}")
    suspend fun externalLogin(@Path("provider") provider: String, @Body body: ExternalLoginRequest): ExternalAuthResponse
}

interface GeoApi {
    @GET("api/countries")
    suspend fun countries(): List<Country>

    @GET("api/countries/languages")
    suspend fun languages(): List<Language>

    @GET("api/countries/places")
    suspend fun places(
        @Query("query") query: String,
        @Query("language") language: String?,
        @Query("limit") limit: Int = 8,
    ): List<Place>
}


interface UsersApi {
    @GET("api/users/travel-styles")
    suspend fun travelStyles(): List<String>

    @GET("api/users/travel-interests")
    suspend fun travelInterests(): List<String>

    @GET("api/users/me/info")
    suspend fun profileInfo(): ProfileInfoResponse

    @PUT("api/users/me")
    suspend fun editProfile(@Body request: EditProfileRequest): Response<Unit>

    @GET("api/users/me/stats")
    suspend fun profileStats(): ProfileStatsResponse

    @GET("api/users/me/countrydex")
    suspend fun countrydex(@Query("language") language: String?): List<CountrydexEntry>
}

interface TripsApi {
    @GET("api/trips")
    suspend fun listTrips(): List<TripSummaryResponse>

    @GET("api/trips/{tripId}")
    suspend fun trip(
        @Path("tripId") tripId: String,
        @Query("language") language: String?,
    ): TripDetailResponse

    @POST("api/trips")
    suspend fun createTrip(@Body body: TripRequest): TripDetailResponse

    @GET("api/trips/destinations/visited")
    suspend fun visitedDestinations(@Query("language") language: String?): List<VisitedDestinationResponse>

    @GET("api/trips/destinations/{placeId}/visits")
    suspend fun destinationVisits(@Path("placeId") placeId: String): List<DestinationVisitResponse>

    @GET("api/trips/{tripId}/destinations")
    suspend fun tripDestinations(
        @Path("tripId") tripId: String,
        @Query("language") language: String?,
    ): List<TripDestinationResponse>

    @PUT("api/trips/{tripId}")
    suspend fun editTrip(
        @Path("tripId") tripId: String,
        @Body body: TripRequest,
        @Query("language") language: String?,
    ): TripDetailResponse

    @DELETE("api/trips/{tripId}")
    suspend fun deleteTrip(@Path("tripId") tripId: String)

    @POST("api/trips/{tripId}/destinations")
    suspend fun addDestination(
        @Path("tripId") tripId: String,
        @Body body: AddDestinationRequest,
    ): TripDestinationResponse

    @GET("api/trips/occupied-dates")
    suspend fun occupiedDates(): List<OccupiedDatesResponse>
}