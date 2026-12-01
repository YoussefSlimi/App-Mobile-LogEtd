package isimm.ing12.logetdmobile.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.data.repository.PaymentRepository
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    bookingId: Long,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val repository = remember { PaymentRepository() }
    val coroutineScope = rememberCoroutineScope()

    var payments by remember { mutableStateOf<List<isimm.ing12.logetdmobile.data.dto.PaymentDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Form state
    var paymentType by remember { mutableStateOf("DEPOSIT") }
    var paymentMethod by remember { mutableStateOf("D17") }
    var amountText by remember { mutableStateOf("") }
    var proofUri by remember { mutableStateOf<Uri?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        proofUri = uri
    }

    fun load() {
        coroutineScope.launch {
            isLoading = true
            repository.listPayments(bookingId).fold(
                onSuccess = { page ->
                    payments = page.content
                    errorMessage = null
                },
                onFailure = { error -> errorMessage = error.localizedMessage }
            )
            isLoading = false
        }
    }

    LaunchedEffect(bookingId) { load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paiements — Réservation #$bookingId") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (isLoading) {
                Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                }
            } else {
                Text("Historique des paiements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                if (payments.isEmpty()) {
                    Text("Aucun paiement déclaré.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                        items(payments) { p ->
                            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${p.paymentType ?: "-"} — ${p.amountMillimes / 1000} TND", fontWeight = FontWeight.Bold)
                                    Text("Méthode : ${p.paymentMethod ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                    Text("Statut : ${p.status ?: "-"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Déclarer un paiement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Text("Type", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("DEPOSIT", "RENT", "CAUTION").forEach { t ->
                        FilterChip(selected = paymentType == t, onClick = { paymentType = t }, label = { Text(t) })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Méthode", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("D17", "BANK_TRANSFER", "CASH").forEach { m ->
                        FilterChip(selected = paymentMethod == m, onClick = { paymentMethod = m }, label = { Text(m) })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Montant (TND)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { picker.launch("image/*") }) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (proofUri == null) "Choisir une preuve" else "Preuve sélectionnée")
                    }
                }

                feedback?.let { f ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(f, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }
                errorMessage?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val amountTnd = amountText.toLongOrNull()
                        if (amountTnd == null || amountTnd <= 0) {
                            feedback = "Montant invalide."
                            return@Button
                        }
                        val uri = proofUri
                        if (uri == null) {
                            feedback = "Veuillez choisir une preuve."
                            return@Button
                        }
                        isSubmitting = true
                        feedback = null
                        coroutineScope.launch {
                            val bytes = context.contentResolver.openInputStream(uri)?.readBytes()
                            if (bytes == null) {
                                feedback = "Impossible de lire la preuve."
                                isSubmitting = false
                                return@launch
                            }
                            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
                            val part = MultipartBody.Part.createFormData(
                                "proof",
                                "proof.jpg",
                                bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                            )
                            repository.declarePayment(
                                bookingId = bookingId,
                                paymentType = paymentType,
                                paymentMethod = paymentMethod,
                                amountMillimes = amountTnd * 1000,
                                proof = part
                            ).fold(
                                onSuccess = {
                                    feedback = "Paiement déclaré."
                                    proofUri = null
                                    amountText = ""
                                    load()
                                },
                                onFailure = { error -> feedback = error.localizedMessage }
                            )
                            isSubmitting = false
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text("Déclarer le paiement")
                }
            }
        }
    }
}
