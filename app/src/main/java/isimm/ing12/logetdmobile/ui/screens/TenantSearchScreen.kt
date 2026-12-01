package isimm.ing12.logetdmobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.ui.components.AccommodationCard
import isimm.ing12.logetdmobile.viewmodel.ListingsQuery
import isimm.ing12.logetdmobile.viewmodel.ListingsViewModel
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    DEFAULT("Par défaut"),
    PRICE_ASC("Prix croissant"),
    PRICE_DESC("Prix décroissant")
}

/**
 * Filters understood by the backend `GET /api/v1/listings` endpoint.
 *
 * Text search and price sorting are applied locally because the backend does
 * not expose full-text search or a sort parameter.
 */
data class SearchFilterState(
    val city: String = "",
    val district: String = "",
    val priceRange: ClosedFloatingPointRange<Float> = 0f..2000f,
    val isFurnishedOnly: Boolean = false,
    val isWifiOnly: Boolean = false,
    val sortOption: SortOption = SortOption.DEFAULT
) {
    val activeFilterCount: Int
        get() = (if (city.isNotBlank()) 1 else 0) +
                (if (district.isNotBlank()) 1 else 0) +
                (if (priceRange.start > MIN_PRICE || priceRange.endInclusive < MAX_PRICE) 1 else 0) +
                (if (isFurnishedOnly) 1 else 0) +
                (if (isWifiOnly) 1 else 0)

    fun toQuery(page: Int = 0, size: Int = 50): ListingsQuery = ListingsQuery(
        city = city.trim().takeIf { it.isNotBlank() },
        district = district.trim().takeIf { it.isNotBlank() },
        budgetMinTnd = priceRange.start.toInt().takeIf { it > MIN_PRICE.toInt() },
        budgetMaxTnd = priceRange.endInclusive.toInt().takeIf { it < MAX_PRICE.toInt() },
        furnished = isFurnishedOnly.takeIf { it },
        internetIncluded = isWifiOnly.takeIf { it },
        page = page,
        size = size
    )

    companion object {
        const val MIN_PRICE = 0f
        const val MAX_PRICE = 2000f
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TenantSearchScreen(
    onNavigateToDetail: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val favoriteIds by app.favoritesRepository.favoriteIds.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    val listingsViewModel: ListingsViewModel = viewModel()
    val listingsState by listingsViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var appliedFilters by remember { mutableStateOf(SearchFilterState()) }
    var draftFilters by remember { mutableStateOf(SearchFilterState()) }
    var showFilterBottomSheet by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState()

    // Server-side search: re-runs only when server-side filters change (not on local sorting).
    LaunchedEffect(appliedFilters.toQuery()) {
        listingsViewModel.load(appliedFilters.toQuery(), force = true)
    }

    val filteredAccommodations = listingsState.listings.filter { item ->
        val query = searchQuery.trim().lowercase()
        query.isBlank() ||
                item.title.lowercase().contains(query) ||
                item.location.lowercase().contains(query) ||
                item.description.lowercase().contains(query)
    }.let { list ->
        when (appliedFilters.sortOption) {
            SortOption.PRICE_ASC -> list.sortedBy { it.price }
            SortOption.PRICE_DESC -> list.sortedByDescending { it.price }
            SortOption.DEFAULT -> list
        }
    }

    fun applyFilters() {
        appliedFilters = draftFilters
        showFilterBottomSheet = false
    }

    fun resetFilters() {
        searchQuery = ""
        appliedFilters = SearchFilterState()
        draftFilters = SearchFilterState()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Rechercher un logement",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Local text search on the backend results (no full-text endpoint exists).
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Titre ou quartier...") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Effacer")
                        }
                    }
                    if (appliedFilters.activeFilterCount > 0) {
                        BadgedBox(
                            badge = { Badge { Text(appliedFilters.activeFilterCount.toString()) } }
                        ) {
                            IconButton(onClick = {
                                draftFilters = appliedFilters
                                showFilterBottomSheet = true
                            }) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Filtres",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    } else {
                        IconButton(onClick = {
                            draftFilters = appliedFilters
                            showFilterBottomSheet = true
                        }) {
                            Icon(imageVector = Icons.Default.FilterList, contentDescription = "Filtres")
                        }
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Local price sorting (backend has no sort parameter).
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(SortOption.entries.toTypedArray()) { option ->
                FilterChip(
                    selected = option == appliedFilters.sortOption,
                    onClick = {
                        appliedFilters = appliedFilters.copy(sortOption = option)
                        draftFilters = draftFilters.copy(sortOption = option)
                    },
                    label = { Text(option.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Results Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredAccommodations.size} résultat(s) trouvé(s)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (appliedFilters.activeFilterCount > 0 || searchQuery.isNotBlank()) {
                OutlinedButton(
                    onClick = { resetFilters() },
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Réinitialiser", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            listingsState.isLoading && listingsState.listings.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            }

            listingsState.errorMessage != null && listingsState.listings.isEmpty() -> {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Connexion au serveur impossible",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = listingsState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { listingsViewModel.retry(appliedFilters.toQuery()) }) {
                            Text("Réessayer")
                        }
                    }
                }
            }

            filteredAccommodations.isEmpty() -> {
                // Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        modifier = Modifier.size(80.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Aucun logement trouvé",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Essayez de modifier vos critères de recherche ou de réinitialiser vos filtres.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(onClick = { resetFilters() }) {
                        Text("Réinitialiser les filtres")
                    }
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredAccommodations, key = { it.id }) { item ->
                        val isFav = item.id in favoriteIds
                        AccommodationCard(
                            item = item.copy(isFavorite = isFav),
                            onFavoriteToggle = { id ->
                                coroutineScope.launch {
                                    app.favoritesRepository.toggleFavorite(id, isFav)
                                }
                            },
                            onClick = { onNavigateToDetail(item.id) }
                        )
                    }
                }
            }
        }
    }

    // Filter Modal Bottom Sheet
    if (showFilterBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterBottomSheet = false },
            sheetState = sheetState
        ) {
            val bottomSheetScrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(bottomSheetScrollState)
            ) {
                Text(
                    text = "Filtres de recherche",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Location filters (server-side)
                Text(
                    text = "Localisation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = draftFilters.city,
                    onValueChange = { draftFilters = draftFilters.copy(city = it) },
                    label = { Text("Ville") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = draftFilters.district,
                    onValueChange = { draftFilters = draftFilters.copy(district = it) },
                    label = { Text("Quartier / district") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Price range (server-side budgetMin/budgetMax in millimes)
                Text(
                    text = "Loyer mensuel : ${draftFilters.priceRange.start.toInt()} TND - ${draftFilters.priceRange.endInclusive.toInt()} TND",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                RangeSlider(
                    value = draftFilters.priceRange,
                    onValueChange = { range ->
                        draftFilters = draftFilters.copy(priceRange = range)
                    },
                    valueRange = SearchFilterState.MIN_PRICE..SearchFilterState.MAX_PRICE,
                    steps = 39,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Amenities (server-side)
                Text(
                    text = "Équipements & Inclusions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = draftFilters.isFurnishedOnly,
                        onCheckedChange = { checked ->
                            draftFilters = draftFilters.copy(isFurnishedOnly = checked)
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Meublé uniquement", style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = draftFilters.isWifiOnly,
                        onCheckedChange = { checked ->
                            draftFilters = draftFilters.copy(isWifiOnly = checked)
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Internet inclus uniquement", style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons inside Bottom Sheet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            draftFilters = SearchFilterState(
                                sortOption = draftFilters.sortOption
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Réinitialiser")
                    }

                    Button(
                        onClick = { applyFilters() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Appliquer", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
