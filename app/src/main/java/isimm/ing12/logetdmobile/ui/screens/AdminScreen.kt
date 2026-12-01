package isimm.ing12.logetdmobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.data.local.UserSession
import isimm.ing12.logetdmobile.data.repository.AdminRepository
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val repository = remember { AdminRepository() }
    val coroutineScope = rememberCoroutineScope()

    var queue by remember { mutableStateOf<isimm.ing12.logetdmobile.data.dto.AdminQueueDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(0) }

    var showProfile by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    // Refuse dialog state
    var refuseTargetId by remember { mutableStateOf<Long?>(null) }
    var refuseReason by remember { mutableStateOf("") }

    fun load() {
        coroutineScope.launch {
            isLoading = true
            repository.queue().fold(
                onSuccess = { queue = it; feedback = null },
                onFailure = { feedback = it.localizedMessage }
            )
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administration") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = { showProfile = true }) {
                        Icon(Icons.Default.Person, contentDescription = "Compte")
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Paramètres")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Annonces à valider", "Signalements", "Paiements en retard").forEachIndexed { index, label ->
                    OutlinedButton(onClick = { selectedTab = index }, enabled = selectedTab != index) {
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            feedback?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) { CircularProgressIndicator() }
            } else {
                when (selectedTab) {
                    0 -> {
                        val pending = queue?.pendingListings.orEmpty()
                        if (pending.isEmpty()) {
                            Text("Aucune annonce en attente.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                                items(pending, key = { it.id }) { listing ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(listing.title, fontWeight = FontWeight.Bold)
                                            Text("Ville : ${listing.city ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                            Text("Quartier : ${listing.district ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                            Text("Adresse exacte : ${listing.exactAddress ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                            Text("Propriétaire ID : ${listing.ownerId ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                            Text("Statut : ${listing.status ?: "-"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (listing.latitude != null && listing.longitude != null) {
                                                Text("Coordonnées : ${listing.latitude}, ${listing.longitude}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(onClick = {
                                                    coroutineScope.launch {
                                                        repository.validateListing(listing.id).fold(
                                                            onSuccess = { feedback = "Annonce #${listing.id} validée."; load() },
                                                            onFailure = { e -> feedback = e.localizedMessage }
                                                        )
                                                    }
                                                }) { Text("Valider") }
                                                OutlinedButton(onClick = { refuseTargetId = listing.id; refuseReason = "" }) { Text("Refuser") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        val reports = queue?.openReports.orEmpty()
                        if (reports.isEmpty()) {
                            Text("Aucun signalement ouvert.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                                items(reports, key = { it.id }) { report ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Signalement #${report.id} — Annonce #${report.listingId}", fontWeight = FontWeight.Bold)
                                            Text("Motif : ${report.reason}", style = MaterialTheme.typography.bodySmall)
                                            report.details?.let { Text("Détails : $it", style = MaterialTheme.typography.bodySmall) }
                                            Text("Statut : ${report.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(onClick = {
                                                    coroutineScope.launch {
                                                        repository.resolveReport(report.id, "Résolu par l'admin.").fold(
                                                            onSuccess = { feedback = "Signalement #${report.id} résolu."; load() },
                                                            onFailure = { e -> feedback = e.localizedMessage }
                                                        )
                                                    }
                                                }) { Text("Résoudre") }
                                                OutlinedButton(onClick = {
                                                    coroutineScope.launch {
                                                        repository.dismissReport(report.id, "Rejeté par l'admin.").fold(
                                                            onSuccess = { feedback = "Signalement #${report.id} rejeté."; load() },
                                                            onFailure = { e -> feedback = e.localizedMessage }
                                                        )
                                                    }
                                                }) { Text("Rejeter") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        val payments = queue?.latePayments.orEmpty()
                        if (payments.isEmpty()) {
                            Text("Aucun paiement en retard.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                                items(payments, key = { it.id }) { p ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Paiement #${p.id} — Réservation #${p.bookingId}", fontWeight = FontWeight.Bold)
                                            Text("Type : ${p.paymentType} — ${p.amountMillimes / 1000} TND", style = MaterialTheme.typography.bodySmall)
                                            Text("Statut : ${p.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(onClick = {
                                                    coroutineScope.launch {
                                                        repository.archivePayment(p.id, "Archivé par l'admin.").fold(
                                                            onSuccess = { feedback = "Paiement #${p.id} archivé."; load() },
                                                            onFailure = { e -> feedback = e.localizedMessage }
                                                        )
                                                    }
                                                }) { Text("Archiver") }
                                                OutlinedButton(onClick = {
                                                    coroutineScope.launch {
                                                        repository.closePayment(p.id, "Clôturé par l'admin.").fold(
                                                            onSuccess = { feedback = "Paiement #${p.id} clôturé."; load() },
                                                            onFailure = { e -> feedback = e.localizedMessage }
                                                        )
                                                    }
                                                }) { Text("Clôturer") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Refuse dialog
    refuseTargetId?.let { id ->
        AlertDialog(
            onDismissRequest = { refuseTargetId = null },
            title = { Text("Refuser l'annonce #$id") },
            text = {
                OutlinedTextField(
                    value = refuseReason,
                    onValueChange = { refuseReason = it },
                    label = { Text("Motif du refus") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            repository.refuseListing(id, refuseReason.ifBlank { "Refusé par l'admin." }).fold(
                                onSuccess = { feedback = "Annonce #$id refusée."; refuseTargetId = null; load() },
                                onFailure = { e -> feedback = e.localizedMessage }
                            )
                        }
                    },
                    enabled = refuseReason.isNotBlank()
                ) { Text("Refuser") }
            },
            dismissButton = { TextButton(onClick = { refuseTargetId = null }) { Text("Annuler") } }
        )
    }

    if (showProfile) {
        val session = app.sessionManager.userSession.collectAsState(initial = isimm.ing12.logetdmobile.data.local.UserSession()).value
        AlertDialog(
            onDismissRequest = { showProfile = false },
            title = { Text("Informations personnelles") },
            text = {
                Column {
                    Text("Nom : ${session.fullName ?: "-"}")
                    Text("Email : ${session.email ?: "-"}")
                    Text("Téléphone : ${session.phone ?: "-"}")
                    Text("Rôle : ${session.role ?: "-"}")
                }
            },
            confirmButton = { TextButton(onClick = { showProfile = false }) { Text("Fermer") } }
        )
    }
    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Paramètres") },
            text = { Text("Langue et thème disponibles dans l'en-tête.") },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Fermer") } }
        )
    }
}
