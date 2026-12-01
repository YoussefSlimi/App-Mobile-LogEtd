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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.data.repository.BookingRepository
import isimm.ing12.logetdmobile.viewmodel.UserRequestsViewModel
import kotlinx.coroutines.launch

@Composable
fun OwnerRequestsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val repository = remember { BookingRepository() }
    val coroutineScope = rememberCoroutineScope()

    val viewModel = remember { UserRequestsViewModel() }
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    var feedback by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Demandes reçues", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            OutlinedButton(onClick = { viewModel.load(force = true) }) { Text("Actualiser") }
        }

        feedback?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.isLoading && state.visits.isEmpty() && state.bookings.isEmpty()) {
            Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) { CircularProgressIndicator() }
        } else if (state.visits.isEmpty() && state.bookings.isEmpty()) {
            Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                Text("Aucune demande", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Les demandes de visite et réservation de vos annonces apparaîtront ici.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
                if (state.visits.isNotEmpty()) {
                    item { Text("Visites", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                    items(state.visits, key = { "v-${it.id}" }) { visit ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Visite #${visit.id} — ${state.listingTitles[visit.listingId] ?: "Annonce #${visit.listingId}"}", fontWeight = FontWeight.Bold)
                                Text("Statut : ${visit.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Prévue le : ${visit.scheduledAt?.take(16)?.replace('T', ' ')}", style = MaterialTheme.typography.bodySmall)
                                if (visit.status == "REQUESTED") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = {
                                        coroutineScope.launch {
                                            repository.confirmVisit(visit.id).fold(
                                                onSuccess = { v ->
                                                    feedback = "Visite confirmée. Code : ${v.proofCode}"
                                                    viewModel.load(force = true)
                                                },
                                                onFailure = { e -> feedback = e.localizedMessage }
                                            )
                                        }
                                    }) { Text("Confirmer la visite") }
                                }
                                visit.proofCode?.let { code ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Code de preuve : $code", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                if (state.bookings.isNotEmpty()) {
                    item { Spacer(modifier = Modifier.height(8.dp)); Text("Réservations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                    items(state.bookings, key = { "b-${it.id}" }) { booking ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Réservation #${booking.id} — ${state.listingTitles[booking.listingId] ?: "Annonce #${booking.listingId}"}", fontWeight = FontWeight.Bold)
                                Text("Statut : ${booking.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Du ${booking.startDate} au ${booking.endDate}", style = MaterialTheme.typography.bodySmall)
                                if (booking.status == "REQUESTED") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            coroutineScope.launch {
                                                repository.acceptBooking(booking.id).fold(
                                                    onSuccess = { feedback = "Réservation acceptée."; viewModel.load(force = true) },
                                                    onFailure = { e -> feedback = e.localizedMessage }
                                                )
                                            }
                                        }) { Text("Accepter") }
                                    }
                                }
                                if (booking.status == "ACCEPTED") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = {
                                        coroutineScope.launch {
                                            repository.markDepositPending(booking.id).fold(
                                                onSuccess = { feedback = "En attente d'acompte."; viewModel.load(force = true) },
                                                onFailure = { e -> feedback = e.localizedMessage }
                                            )
                                        }
                                    }) { Text("Acompte en attente") }
                                }
                                if (booking.status == "DEPOSIT_PENDING") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = {
                                        coroutineScope.launch {
                                            repository.confirmBookingDeposit(booking.id).fold(
                                                onSuccess = { feedback = "Réservation confirmée."; viewModel.load(force = true) },
                                                onFailure = { e -> feedback = e.localizedMessage }
                                            )
                                        }
                                    }) { Text("Confirmer l'acompte") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
