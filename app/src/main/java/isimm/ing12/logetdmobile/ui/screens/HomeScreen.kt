package isimm.ing12.logetdmobile.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Tenant Bottom Navigation Tabs.
 */
enum class TenantTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        title = "Accueil",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    SEARCH(
        title = "Recherche",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search
    ),
    FAVORITES(
        title = "Favoris",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    BOOKINGS(
        title = "Réservations",
        selectedIcon = Icons.Filled.Event,
        unselectedIcon = Icons.AutoMirrored.Outlined.EventNote
    ),
    PROFILE(
        title = "Profil",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.PersonOutline
    )
}

/**
 * Main Tenant Home Container featuring 5 bottom navigation tabs.
 */
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onNavigateToDetail: (Long) -> Unit = {},
    onNavigateToMessages: (Long) -> Unit = {},
    onNavigateToPayments: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(TenantTab.HOME) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                TenantTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title
                            )
                        },
                        label = { Text(tab.title) }
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (selectedTab) {
            TenantTab.HOME -> TenantHomeScreen(
                onNavigateToDetail = onNavigateToDetail,
                modifier = contentModifier
            )
            TenantTab.SEARCH -> TenantSearchScreen(
                onNavigateToDetail = onNavigateToDetail,
                modifier = contentModifier
            )
            TenantTab.FAVORITES -> TenantFavoritesScreen(
                onNavigateToDetail = onNavigateToDetail,
                modifier = contentModifier
            )
            TenantTab.BOOKINGS -> TenantBookingsScreen(
                onExploreClick = { selectedTab = TenantTab.HOME },
                onNavigateToMessages = onNavigateToMessages,
                onNavigateToPayments = onNavigateToPayments,
                modifier = contentModifier
            )
            TenantTab.PROFILE -> TenantProfileScreen(
                onLogout = onLogout,
                onNavigateToBookings = { selectedTab = TenantTab.BOOKINGS },
                modifier = contentModifier
            )
        }
    }
}
