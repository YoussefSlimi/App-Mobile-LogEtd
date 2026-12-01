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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.data.dto.CreateListingRequest
import isimm.ing12.logetdmobile.data.repository.ListingRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OwnerAccommodationFormScreen(
    accommodationId: Long = 0L,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val coroutineScope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var accommodationType by remember { mutableStateOf("Studio") }
    var description by remember { mutableStateOf("") }
    var isFurnished by remember { mutableStateOf(true) }
    var hasWifi by remember { mutableStateOf(true) }
    var isActive by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val typeOptions = listOf("Studio", "Appartement", "Chambre", "Colocation")
    val scrollState = rememberScrollState()

    // Load existing accommodation if editing (accommodationId != 0L)
    LaunchedEffect(accommodationId) {
        if (accommodationId != 0L) {
            val existing = app.ownerAccommodationRepository.getById(accommodationId)
            existing?.let {
                title = it.title
                location = it.location
                priceText = it.price.toString()
                accommodationType = it.accommodationType
                description = it.description
                isFurnished = it.isFurnished
                hasWifi = it.hasWifi
                isActive = it.isActive
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (accommodationId == 0L) "Ajouter un logement" else "Modifier le logement")
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(scrollState)
        ) {
            // Title
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                label = { Text("Titre de l'annonce *") },
                placeholder = { Text("ex: Studio S+1 Lumineux proche ISIMM") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Accommodation Type Selection
            Text(
                text = "Type de logement",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                typeOptions.forEach { type ->
                    FilterChip(
                        selected = type == accommodationType,
                        onClick = {
                            accommodationType = type
                            errorMessage = null
                        },
                        label = { Text(type) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Location
            OutlinedTextField(
                value = location,
                onValueChange = {
                    location = it
                    errorMessage = null
                },
                label = { Text("Localisation *") },
                placeholder = { Text("ex: Monastir - Cité Ennasr") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Monthly Price
            OutlinedTextField(
                value = priceText,
                onValueChange = {
                    priceText = it
                    errorMessage = null
                },
                label = { Text("Loyer mensuel (TND) *") },
                placeholder = { Text("ex: 380") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Payments, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    errorMessage = null
                },
                label = { Text("Description détaillée *") },
                placeholder = { Text("Présentez le logement, la proximité des facultés, la cuisine...") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Amenities Switches
            Text(
                text = "Équipements & Statut",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Entièrement meublé", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = isFurnished,
                    onCheckedChange = { isFurnished = it }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Connexion Wifi disponible", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = hasWifi,
                    onCheckedChange = { hasWifi = it }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Annonce active (visible par les étudiants)", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = isActive,
                    onCheckedChange = { isActive = it }
                )
            }

            // Error Display Card
            errorMessage?.let { err ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Submit Button
            Button(
                onClick = {
                    if (title.isBlank()) {
                        errorMessage = "Veuillez saisir le titre de l'annonce."
                        return@Button
                    }
                    if (location.isBlank()) {
                        errorMessage = "Veuillez préciser la localisation."
                        return@Button
                    }
                    if (description.isBlank()) {
                        errorMessage = "Veuillez fournir une description du logement."
                        return@Button
                    }

                    val city = location.substringBefore("-").trim().ifBlank { location.trim() }
                    val district = location.substringAfter("-", "").trim().ifBlank { null }

                    val repository = ListingRepository()
                    coroutineScope.launch {
                        repository.createListing(
                            CreateListingRequest(
                                title = title.trim(),
                                description = description.trim(),
                                city = city,
                                exactAddress = location.trim(),
                                genderRule = "MIXED",
                                district = district,
                                furnished = isFurnished,
                                chargesIncluded = false,
                                internetIncluded = hasWifi
                            )
                        ).fold(
                            onSuccess = { created ->
                                app.ownerListingRegistry.add(created.id)
                                onBackClick()
                            },
                            onFailure = { error ->
                                errorMessage = error.localizedMessage ?: "Erreur lors de la création."
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (accommodationId == 0L) "Ajouter le logement" else "Enregistrer les modifications",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
