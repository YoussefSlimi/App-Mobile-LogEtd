package isimm.ing12.logetdmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.data.model.AccommodationItem
import isimm.ing12.logetdmobile.data.model.MockData
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.repository.ReportRepository
import isimm.ing12.logetdmobile.data.repository.toAccommodationItem
import isimm.ing12.logetdmobile.viewmodel.ListingDetailViewModel
import kotlinx.coroutines.launch

/**
 * Screen displaying detailed information about a student accommodation listing.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccommodationDetailScreen(
    accommodationId: Long,
    onBackClick: () -> Unit,
    onNavigateToVisit: (Long) -> Unit = {},
    onNavigateToBooking: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val favoriteIds by app.favoritesRepository.favoriteIds.collectAsState(initial = emptyList())
    val detailViewModel: ListingDetailViewModel = viewModel()
    val detailState by detailViewModel.uiState.collectAsState()

    var localItem: AccommodationItem? by remember(accommodationId) {
        mutableStateOf(MockData.sampleAccommodations.find { it.id == accommodationId })
    }

    LaunchedEffect(accommodationId) {
        detailViewModel.load(accommodationId)
        val ownerEntity = app.ownerAccommodationRepository.getById(accommodationId)
        if (ownerEntity != null) {
            localItem = ownerEntity.toAccommodationItem()
        }
    }

    // Backend data wins; local mock/Room data is only a fallback while migrating screens.
    val item = detailState.listing ?: localItem

    val reportRepository = remember { ReportRepository() }
    val coroutineScope = rememberCoroutineScope()
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("FAKE_LISTING") }
    var reportDetails by remember { mutableStateOf("") }
    var isReporting by remember { mutableStateOf(false) }
    var reportFeedback by remember { mutableStateOf<String?>(null) }

    if (item == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Détails du logement") },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retour"
                            )
                        }
                    }
                )
            },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (detailState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(
                        text = detailState.errorMessage ?: "Annonce introuvable.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { detailViewModel.load(accommodationId, force = true) }) {
                        Text("Réessayer")
                    }
                }
            }
        }
        return
    }
    val isFavorite = item.id in favoriteIds
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails du logement") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            app.favoritesRepository.toggleFavorite(item.id, isFavorite)
                            val msg = if (!isFavorite) "Ajouté aux favoris !" else "Retiré des favoris"
                            snackbarHostState.showSnackbar(msg)
                        }
                    }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigateToVisit(item.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Demander une visite", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onNavigateToBooking(item.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Réserver", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            // Hero Image Placeholder Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                val photoUrls = item.photoUrls.mapNotNull { ApiConstants.absoluteUrl(it) }

                if (photoUrls.isEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.Center)
                    )
                } else {
                    val pagerState = rememberPagerState(pageCount = { photoUrls.size })
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.matchParentSize()
                    ) { page ->
                        AsyncImage(
                            model = photoUrls[page],
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    if (photoUrls.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(photoUrls.size) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (index == pagerState.currentPage) 10.dp else 6.dp)
                                        .background(
                                            if (index == pagerState.currentPage) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                // Type Badge Top Left (hidden when the backend does not expose a type)
                if (item.type.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = item.type,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Rating Badge Top Right (only for real ratings; the backend has none)
                if (item.rating > 0.0) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = Color(0xFFFFB800),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${item.rating} / 5.0",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Main Content Body
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Price Section Card (only when a real cost exists)
                if (item.price > 0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (item.places.isNotEmpty()) "Coût mensuel le plus bas" else "Loyer mensuel",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${item.price} TND",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = " / mois",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Feature Chips Flow (only real backend values)
                if (item.bedrooms > 0 || item.isFurnished || item.wifiAvailable) {
                    Text(
                        text = "Caractéristiques principales",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (item.bedrooms > 0) {
                            AssistChip(
                                onClick = {},
                                label = { Text("${item.bedrooms} place(s)") },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.KingBed, contentDescription = null)
                                }
                            )
                        }
                        if (item.isFurnished) {
                            AssistChip(
                                onClick = {},
                                label = { Text("Meublé") },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        }
                        if (item.wifiAvailable) {
                            AssistChip(
                                onClick = {},
                                label = { Text("Internet inclus") },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Wifi, contentDescription = null)
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Description (only if the backend provides one)
                if (item.description.isNotBlank()) {
                    Text(
                        text = "Description du logement",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Real places exposed by the backend
                if (item.places.isNotEmpty()) {
                    Text(
                        text = "Places disponibles",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    item.places.forEach { place ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = place.label.ifBlank { "Place" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Loyer : ${place.monthlyRentTnd} TND / mois",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (place.chargesTnd > 0) {
                                    Text(
                                        text = "Charges : ${place.chargesTnd} TND / mois",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                if (place.estimationsTnd > 0) {
                                    Text(
                                        text = "Estimations : ${place.estimationsTnd} TND / mois",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = "Coût réel : ${place.realMonthlyCostTnd} TND / mois",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Map action (open location in the device's maps app)
                if (item.latitude != null && item.longitude != null) {
                    OutlinedButton(
                        onClick = {
                            val uri = android.net.Uri.parse("geo:${item.latitude},${item.longitude}?q=${item.latitude},${item.longitude}(${android.net.Uri.encode(item.title)})")
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                            intent.setPackage("com.google.android.apps.maps")
                            try {
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                val fallback = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                                context.startActivity(fallback)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Voir sur la carte")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Report action (mirrors the web "report listing" feature)
                OutlinedButton(
                    onClick = { showReportDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Signaler cette annonce")
                }

                reportFeedback?.let { feedback ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showReportDialog && item != null) {
        AlertDialog(
            onDismissRequest = { if (!isReporting) showReportDialog = false },
            title = { Text("Signaler l'annonce") },
            text = {
                Column {
                    Text("Motif", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "FAKE_LISTING" to "Annonce fictive",
                            "INAPPROPRIATE_PHOTO" to "Photo inappropriée",
                            "SCAM" to "Arnaque",
                            "OTHER" to "Autre"
                        ).forEach { (value, label) ->
                            FilterChip(
                                selected = reportReason == value,
                                onClick = { reportReason = value },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it },
                        label = { Text("Détails (facultatif)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isReporting = true
                        reportFeedback = null
                        coroutineScope.launch {
                            reportRepository.createReport(
                                listingId = item.id,
                                reason = reportReason,
                                details = reportDetails.ifBlank { null }
                            ).fold(
                                onSuccess = {
                                    reportFeedback = "Signalement envoyé. Merci."
                                    showReportDialog = false
                                    reportDetails = ""
                                },
                                onFailure = { error ->
                                    reportFeedback = error.localizedMessage ?: "Échec du signalement."
                                }
                            )
                            isReporting = false
                        }
                    },
                    enabled = !isReporting
                ) {
                    Text(if (isReporting) "Envoi..." else "Envoyer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }, enabled = !isReporting) {
                    Text("Annuler")
                }
            }
        )
    }
}
