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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import isimm.ing12.logetdmobile.LogEtdApplication
import isimm.ing12.logetdmobile.data.dto.CreatePlaceRequest
import isimm.ing12.logetdmobile.data.repository.ListingRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerPlaceScreen(
    accommodationId: Long,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as LogEtdApplication
    val repository = remember { ListingRepository() }
    val coroutineScope = rememberCoroutineScope()

    var label by remember { mutableStateOf("") }
    var rentText by remember { mutableStateOf("") }
    var chargesText by remember { mutableStateOf("0") }
    var estimations by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter une place") },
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
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Libellé (ex: Chambre 1)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = rentText, onValueChange = { rentText = it }, label = { Text("Loyer mensuel (TND)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(value = chargesText, onValueChange = { chargesText = it }, label = { Text("Charges (TND)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(value = estimations, onValueChange = { estimations = it }, label = { Text("Estimations (texte, optionnel)") }, modifier = Modifier.fillMaxWidth())

            feedback?.let { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }

            Button(
                onClick = {
                    val rent = rentText.toLongOrNull()
                    if (label.isBlank() || rent == null || rent < 0) {
                        feedback = "Libellé et loyer valides requis."
                        return@Button
                    }
                    isSubmitting = true
                    feedback = null
                    coroutineScope.launch {
                        repository.addPlace(
                            accommodationId,
                            CreatePlaceRequest(
                                label = label.trim(),
                                monthlyRentMillimes = rent * 1000,
                                chargesMillimes = (chargesText.toLongOrNull() ?: 0) * 1000,
                                estimations = estimations.ifBlank { null },
                                estimationsMillimes = 0
                            )
                        ).fold(
                            onSuccess = {
                                feedback = "Place ajoutée."
                                label = ""; rentText = ""; chargesText = "0"; estimations = ""
                            },
                            onFailure = { e -> feedback = e.localizedMessage }
                        )
                        isSubmitting = false
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Ajouter la place")
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onBackClick, modifier = Modifier.fillMaxWidth()) {
                Text("Terminer")
            }
        }
    }
}
