package app.kupe.ui.navigation

import app.kupe.ui.profile.edit.EditProfileViewModel
import app.kupe.ui.profile.edit.EditProfileScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.kupe.di.AppContainer
import app.kupe.ui.countrydex.CountrydexScreen
import app.kupe.ui.countrydex.CountrydexViewModel
import app.kupe.ui.profile.ProfileScreen
import app.kupe.ui.profile.ProfileViewModel
import app.kupe.ui.trips.list.TripsScreen
import app.kupe.ui.trips.list.TripsViewModel
import app.kupe.ui.auth.login.LoginViewModel
import app.kupe.ui.auth.CountrySearchViewModel
import app.kupe.ui.auth.LanguageSearchViewModel
import app.kupe.ui.auth.ProfilePhotoScreen
import app.kupe.ui.auth.RegistrationViewModel
import app.kupe.ui.auth.TravelInterestViewModel
import app.kupe.ui.auth.login.LoginScreen
import app.kupe.ui.auth.register.bio_step.BioScreen
import app.kupe.ui.auth.register.country_step.CountryScreen
import app.kupe.ui.auth.register.credentials_step.CredentialsScreen
import app.kupe.ui.auth.register.languages_step.LanguagesScreen
import app.kupe.ui.auth.register.travel_interests_step.TravelInterestsScreen
import app.kupe.ui.auth.register.travel_style_step.TravelStyleScreen
import app.kupe.ui.auth.register.travel_style_step.TravelStyleViewModel
import app.kupe.ui.auth.register.username_step.UsernameScreen
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.map.MapScreen
import app.kupe.ui.trips.create.CreateTripScreen
import app.kupe.ui.trips.create.CreateTripViewModel
import app.kupe.ui.trips.destinations.AddDestinationViewModel
import app.kupe.ui.trips.detail.TripDetailScreen
import app.kupe.ui.trips.detail.TripDetailViewModel
import app.kupe.ui.trips.edit.EditTripScreen
import app.kupe.ui.trips.edit.EditTripViewModel
import app.kupe.ui.welcome.WelcomeScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val HOME = "home"
    const val TRIPS = "my-trips"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "profile/edit"
    const val COUNTRYDEX = "profile/countrydex"
    const val CREATE_TRIP = "trips/create"
    const val TRIP_ID_ARG = "tripId"
    const val TRIP_DETAIL = "trips/{$TRIP_ID_ARG}"
    const val EDIT_TRIP = "trips/{$TRIP_ID_ARG}/edit"
    const val REGISTER = "register"
    const val REG_CREDENTIALS = "register/credentials"
    const val REG_USERNAME = "register/username"
    const val REG_BIO = "register/bio"
    const val REG_TRAVEL_STYLE = "register/travel_style"
    const val REG_INTERESTS = "register/interests"
    const val REG_COUNTRY = "register/country"
    const val REG_LANGUAGES = "register/languages"
    const val REG_PHOTO = "register/photo"

    fun tripDetail(tripId: String) = "trips/$tripId"
    fun editTrip(tripId: String) = "trips/$tripId/edit"
}

@Composable
fun KupeApp(container: AppContainer) {
    val navController = rememberNavController()
    val auth = container.authRepository
    val scope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        startDestination = if (auth.hasSession.first()) Routes.HOME else Routes.WELCOME
    }

    val hasSession by auth.hasSession.collectAsStateWithLifecycle(initialValue = null)
    LaunchedEffect(hasSession) {
        val currentRoute = navController.currentDestination?.route
        if (hasSession == false && MainDestination.entries.any { it.route == currentRoute }) {
            navController.navigate(Routes.WELCOME) { popUpTo(navController.graph.id) { inclusive = true } }
        }
    }

    val start = startDestination
    if (start == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }

    val goHome: () -> Unit = {
        navController.navigate(Routes.HOME) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateMain: (MainDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(navController = navController, startDestination = start, modifier = Modifier.fillMaxSize()) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onLogin = { navController.navigate(Routes.LOGIN) },
                onRegister = { navController.navigate(Routes.REGISTER) },
            )
        }
        composable(Routes.LOGIN) {
            val vm: LoginViewModel = viewModel(factory = LoginViewModel.factory(container))
            LoginScreen(
                viewModel = vm,
                googleProvider = container.googleIdTokenProvider,
                onBack = { navController.popBackStack() },
                onLoggedIn = goHome,
            )
        }
        composable(Routes.HOME) {
            val vm: DestinationSearchViewModel = viewModel(factory = DestinationSearchViewModel.factory(container))
            MapScreen(
                viewModel = vm,
                onCreateTrip = { navController.navigate(Routes.CREATE_TRIP) },
                onLogout = { scope.launch { auth.logout() } },
                onNavigate = navigateMain,
                onTripDetails = { tripId -> navController.navigate(Routes.tripDetail(tripId)) },
            )
        }
        composable(Routes.TRIPS) {
            val vm: TripsViewModel = viewModel(factory = TripsViewModel.factory(container))
            val addDestinationVm: AddDestinationViewModel = viewModel(factory = AddDestinationViewModel.factory(container))
            val searchVm: DestinationSearchViewModel = viewModel(factory = DestinationSearchViewModel.factory(container))
            TripsScreen(
                viewModel = vm,
                addDestinationViewModel = addDestinationVm,
                searchViewModel = searchVm,
                onNavigate = navigateMain,
                onCreateTrip = { navController.navigate(Routes.CREATE_TRIP) },
                onTripClick = { tripId -> navController.navigate(Routes.tripDetail(tripId)) },
            )
        }
        composable(Routes.PROFILE) {
            val vm: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(container))
            ProfileScreen(
                viewModel = vm,
                onNavigate = navigateMain,
                onEdit = { navController.navigate(Routes.EDIT_PROFILE) },
                onCountrydex = { navController.navigate(Routes.COUNTRYDEX) { launchSingleTop = true } },
            )
        }
        composable(Routes.COUNTRYDEX) {
            CountrydexScreen(
                viewModel = viewModel(factory = CountrydexViewModel.factory(container)),
                onNavigate = navigateMain,
                onBackToProfile = { navController.popBackStack(Routes.PROFILE, inclusive = false) },
            )
        }
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                viewModel = viewModel(factory = EditProfileViewModel.factory(container)),
                countrySearchViewModel = viewModel(factory = CountrySearchViewModel.factory(container)),
                languageSearchViewModel = viewModel(factory = LanguageSearchViewModel.factory(container)),
                stylesViewModel = viewModel(factory = TravelStyleViewModel.factory(container)),
                interestsViewModel = viewModel(factory = TravelInterestViewModel.factory(container)),
                onBack = { navController.popBackStack(Routes.PROFILE, inclusive = false) },
                onNavigate = navigateMain,
            )
        }
        composable(Routes.CREATE_TRIP) {
            val vm: CreateTripViewModel = viewModel(factory = CreateTripViewModel.factory(container))
            val searchVm: DestinationSearchViewModel = viewModel(factory = DestinationSearchViewModel.factory(container))
            CreateTripScreen(
                viewModel = vm,
                searchViewModel = searchVm,
                onBack = { navController.popBackStack() },
                onCreated = { tripId ->
                    navController.navigate(Routes.tripDetail(tripId)) {
                        popUpTo(Routes.CREATE_TRIP) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigate = navigateMain,
            )
        }
        composable(
            route = Routes.TRIP_DETAIL,
            arguments = listOf(navArgument(Routes.TRIP_ID_ARG) { type = NavType.StringType }),
        ) { entry ->
            val tripId = entry.arguments?.getString(Routes.TRIP_ID_ARG).orEmpty()
            val vm: TripDetailViewModel = viewModel(factory = TripDetailViewModel.factory(container, tripId))
            val addDestinationVm: AddDestinationViewModel = viewModel(factory = AddDestinationViewModel.factory(container))
            val searchVm: DestinationSearchViewModel = viewModel(factory = DestinationSearchViewModel.factory(container))
            TripDetailScreen(
                viewModel = vm,
                addDestinationViewModel = addDestinationVm,
                searchViewModel = searchVm,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.editTrip(tripId)) },
                onNavigate = navigateMain,
            )
        }
        composable(
            route = Routes.EDIT_TRIP,
            arguments = listOf(navArgument(Routes.TRIP_ID_ARG) { type = NavType.StringType }),
        ) { entry ->
            val tripId = entry.arguments?.getString(Routes.TRIP_ID_ARG).orEmpty()
            val vm: EditTripViewModel = viewModel(factory = EditTripViewModel.factory(container, tripId))
            val searchVm: DestinationSearchViewModel = viewModel(factory = DestinationSearchViewModel.factory(container))
            EditTripScreen(
                viewModel = vm,
                searchViewModel = searchVm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onDeleted = {
                    if (!navController.popBackStack(Routes.TRIP_DETAIL, inclusive = true)) {
                        navController.popBackStack()
                    }
                },
                onNavigate = navigateMain,
            )
        }
        navigation(startDestination = Routes.REG_CREDENTIALS, route = Routes.REGISTER) {
            composable(Routes.REG_CREDENTIALS) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                CredentialsScreen(
                    viewModel = vm,
                    googleProvider = container.googleIdTokenProvider,
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Routes.REG_USERNAME) },
                    onAuthenticated = goHome,
                )
            }
            composable(Routes.REG_USERNAME) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                UsernameScreen(
                    viewModel = vm,
                    onBack = { vm.discardPendingRegistration(); navController.popBackStack() },
                    onNext = { navController.navigate(Routes.REG_BIO) },
                )
            }
            composable(Routes.REG_BIO) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                BioScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.REG_TRAVEL_STYLE) },
                )
            }
            composable(Routes.REG_TRAVEL_STYLE) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                val styles: TravelStyleViewModel = viewModel(factory = TravelStyleViewModel.factory(container))
                TravelStyleScreen(
                    viewModel = vm,
                    stylesViewModel = styles,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.REG_INTERESTS) },
                )
            }
            composable(Routes.REG_INTERESTS) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                val interests: TravelInterestViewModel = viewModel(factory = TravelInterestViewModel.factory(container))
                TravelInterestsScreen(
                    viewModel = vm,
                    interestsViewModel = interests,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.REG_COUNTRY) },
                )
            }
            composable(Routes.REG_COUNTRY) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                val search: CountrySearchViewModel = viewModel(factory = CountrySearchViewModel.factory(container))
                CountryScreen(
                    viewModel = vm,
                    searchViewModel = search,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.REG_LANGUAGES) },
                )
            }
            composable(Routes.REG_LANGUAGES) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                val search: LanguageSearchViewModel = viewModel(factory = LanguageSearchViewModel.factory(container))
                LanguagesScreen(
                    viewModel = vm,
                    searchViewModel = search,
                    onBack = { navController.popBackStack() },
                    onNext = { navController.navigate(Routes.REG_PHOTO) },
                )
            }
            composable(Routes.REG_PHOTO) { entry ->
                val vm = entry.registrationViewModel(navController, container)
                ProfilePhotoScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onRestart = { navController.popBackStack(Routes.REG_CREDENTIALS, inclusive = false) },
                    onUsernameRejected = { navController.popBackStack(Routes.REG_USERNAME, inclusive = false) },
                    onCompleted = goHome,
                )
            }
        }
    }
}

@Composable
private fun NavBackStackEntry.registrationViewModel(navController: NavController, container: AppContainer): RegistrationViewModel {
    val graphEntry = remember(this) { navController.getBackStackEntry(Routes.REGISTER) }
    return viewModel(graphEntry, factory = RegistrationViewModel.factory(container))
}