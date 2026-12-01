package isimm.ing12.logetdmobile.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.ui.screens.AccommodationDetailScreen
import isimm.ing12.logetdmobile.ui.screens.AdminScreen
import isimm.ing12.logetdmobile.ui.screens.BookingRequestScreen
import isimm.ing12.logetdmobile.ui.screens.HomeScreen
import isimm.ing12.logetdmobile.ui.screens.LandingScreen
import isimm.ing12.logetdmobile.ui.screens.LoginScreen
import isimm.ing12.logetdmobile.ui.screens.MessagesScreen
import isimm.ing12.logetdmobile.ui.screens.PaymentsScreen
import isimm.ing12.logetdmobile.ui.screens.OwnerAccommodationFormScreen
import isimm.ing12.logetdmobile.ui.screens.OwnerHomeScreen
import isimm.ing12.logetdmobile.ui.screens.OwnerPhotosScreen
import isimm.ing12.logetdmobile.ui.screens.OwnerPlaceScreen
import isimm.ing12.logetdmobile.ui.screens.RegisterScreen
import isimm.ing12.logetdmobile.ui.screens.VisitRequestScreen

/**
 * Navigation routes definitions.
 */
object NavRoutes {
    const val LANDING = "landing"
    const val ADMIN = "admin"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val OWNER_HOME = "owner_home"
    const val OWNER_ACCOMMODATION_FORM = "owner_accommodation_form?accommodationId={accommodationId}"
    const val OWNER_PHOTOS = "owner_photos/{accommodationId}"
    const val OWNER_PLACE = "owner_place/{accommodationId}"
    const val ACCOMMODATION_DETAIL = "accommodation_detail/{accommodationId}"
    const val ACCOMMODATION_VISIT = "accommodation_visit/{accommodationId}"
    const val ACCOMMODATION_BOOKING = "accommodation_booking/{accommodationId}"
    const val MESSAGES = "messages/{bookingId}"
    const val PAYMENTS = "payments/{bookingId}"

    fun accommodationDetail(id: Long): String = "accommodation_detail/$id"
    fun accommodationVisit(id: Long): String = "accommodation_visit/$id"
    fun accommodationBooking(id: Long): String = "accommodation_booking/$id"
    fun messages(id: Long): String = "messages/$id"
    fun payments(id: Long): String = "payments/$id"
    fun ownerAccommodationForm(id: Long = 0L): String = "owner_accommodation_form?accommodationId=$id"
    fun ownerPhotos(id: Long): String = "owner_photos/$id"
    fun ownerPlace(id: Long): String = "owner_place/$id"
}

/**
 * Top-level Jetpack Navigation graph for the application.
 */
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val userSessionState by app.sessionManager.userSession.collectAsState(initial = null)

    // Wait until DataStore initial session state is resolved
    val currentSession = userSessionState ?: run {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val calculatedStartDestination = if (currentSession.isLoggedIn) {
        when {
            currentSession.role.equals("ADMIN", ignoreCase = true) -> NavRoutes.ADMIN
            currentSession.role.equals("OWNER", ignoreCase = true) -> NavRoutes.OWNER_HOME
            else -> NavRoutes.HOME
        }
    } else {
        NavRoutes.LANDING
    }

    NavHost(
        navController = navController,
        startDestination = calculatedStartDestination,
        modifier = modifier,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)) + fadeIn(tween(300)) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 4 }, animationSpec = tween(300)) + fadeOut(tween(200)) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 4 }, animationSpec = tween(300)) + fadeIn(tween(300)) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300)) + fadeOut(tween(200)) }
    ) {
        composable(NavRoutes.LANDING) {
            LandingScreen(
                onNavigateToLogin = { navController.navigate(NavRoutes.LOGIN) },
                onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) },
                onBrowseListings = { navController.navigate(NavRoutes.LOGIN) }
            )
        }
        composable(NavRoutes.ADMIN) {
            AdminScreen(
                onBackClick = {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(NavRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { userRole ->
                    val targetRoute = if (userRole.equals("OWNER", ignoreCase = true)) {
                        NavRoutes.OWNER_HOME
                    } else {
                        NavRoutes.HOME
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.REGISTER)
                }
            )
        }
        composable(NavRoutes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { userRole ->
                    val targetRoute = if (userRole.equals("OWNER", ignoreCase = true)) {
                        NavRoutes.OWNER_HOME
                    } else {
                        NavRoutes.HOME
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(NavRoutes.HOME) {
            HomeScreen(
                onLogout = {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToDetail = { accommodationId ->
                    navController.navigate(NavRoutes.accommodationDetail(accommodationId))
                },
                onNavigateToMessages = { bookingId ->
                    navController.navigate(NavRoutes.messages(bookingId))
                },
                onNavigateToPayments = { bookingId ->
                    navController.navigate(NavRoutes.payments(bookingId))
                }
            )
        }
        composable(NavRoutes.OWNER_HOME) {
            OwnerHomeScreen(
                onLogout = {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToAdd = {
                    navController.navigate(NavRoutes.ownerAccommodationForm(0L))
                },
                onNavigateToPhotos = { id ->
                    navController.navigate(NavRoutes.ownerPhotos(id))
                }
            )
        }
        composable(
            route = NavRoutes.OWNER_ACCOMMODATION_FORM,
            arguments = listOf(
                navArgument("accommodationId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val accommodationId = backStackEntry.arguments?.getLong("accommodationId") ?: 0L
            OwnerAccommodationFormScreen(
                accommodationId = accommodationId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = NavRoutes.OWNER_PHOTOS,
            arguments = listOf(navArgument("accommodationId") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("accommodationId") ?: 1L
            OwnerPhotosScreen(
                accommodationId = id,
                onBackClick = { navController.popBackStack() },
                onNavigateToPlace = { pid -> navController.navigate(NavRoutes.ownerPlace(pid)) }
            )
        }
        composable(
            route = NavRoutes.OWNER_PLACE,
            arguments = listOf(navArgument("accommodationId") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("accommodationId") ?: 1L
            OwnerPlaceScreen(
                accommodationId = id,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = NavRoutes.ACCOMMODATION_DETAIL,
            arguments = listOf(
                navArgument("accommodationId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val accommodationId = backStackEntry.arguments?.getLong("accommodationId") ?: 1L
            AccommodationDetailScreen(
                accommodationId = accommodationId,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToVisit = { id ->
                    navController.navigate(NavRoutes.accommodationVisit(id))
                },
                onNavigateToBooking = { id ->
                    navController.navigate(NavRoutes.accommodationBooking(id))
                }
            )
        }
        composable(
            route = NavRoutes.ACCOMMODATION_VISIT,
            arguments = listOf(
                navArgument("accommodationId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val accommodationId = backStackEntry.arguments?.getLong("accommodationId") ?: 1L
            VisitRequestScreen(
                accommodationId = accommodationId,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToBookings = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = NavRoutes.ACCOMMODATION_BOOKING,
            arguments = listOf(
                navArgument("accommodationId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val accommodationId = backStackEntry.arguments?.getLong("accommodationId") ?: 1L
            BookingRequestScreen(
                accommodationId = accommodationId,
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToBookings = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = NavRoutes.MESSAGES,
            arguments = listOf(navArgument("bookingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getLong("bookingId") ?: 1L
            MessagesScreen(
                bookingId = bookingId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = NavRoutes.PAYMENTS,
            arguments = listOf(navArgument("bookingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getLong("bookingId") ?: 1L
            PaymentsScreen(
                bookingId = bookingId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
