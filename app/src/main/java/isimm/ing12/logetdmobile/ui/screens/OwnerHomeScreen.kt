package isimm.ing12.logetdmobile.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.PersonOutline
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
 * Bottom Navigation Tabs for the OWNER role.
 */
enum class OwnerTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD(
        title = "Dashboard",
        selectedIcon = Icons.Filled.HomeWork,
        unselectedIcon = Icons.Outlined.HomeWork
    ),
    ACCOMMODATIONS(
        title = "Logements",
        selectedIcon = Icons.AutoMirrored.Filled.ListAlt,
        unselectedIcon = Icons.AutoMirrored.Outlined.ListAlt
    ),
    REQUESTS(
        title = "Demandes",
        selectedIcon = Icons.Filled.Inbox,
        unselectedIcon = Icons.Outlined.Inbox
    ),
    PROFILE(
        title = "Profil",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.PersonOutline
    )
}

/**
 * Main Owner Container featuring 4 bottom navigation tabs.
 */
@Composable
fun OwnerHomeScreen(
    onLogout: () -> Unit,
    onNavigateToAdd: () -> Unit = {},
    onNavigateToPhotos: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(OwnerTab.DASHBOARD) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                OwnerTab.entries.forEach { tab ->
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
            OwnerTab.DASHBOARD -> OwnerDashboardScreen(
                onNavigateToAdd = onNavigateToAdd,
                onNavigateToAccommodations = { selectedTab = OwnerTab.ACCOMMODATIONS },
                onNavigateToRequests = { selectedTab = OwnerTab.REQUESTS },
                modifier = contentModifier
            )
            OwnerTab.ACCOMMODATIONS -> OwnerAccommodationsScreen(
                onNavigateToAdd = onNavigateToAdd,
                onNavigateToPhotos = onNavigateToPhotos,
                modifier = contentModifier
            )
            OwnerTab.REQUESTS -> OwnerRequestsScreen(
                modifier = contentModifier
            )
            OwnerTab.PROFILE -> OwnerProfileScreen(
                onLogout = onLogout,
                onNavigateToAccommodations = { selectedTab = OwnerTab.ACCOMMODATIONS },
                modifier = contentModifier
            )
        }
    }
}
