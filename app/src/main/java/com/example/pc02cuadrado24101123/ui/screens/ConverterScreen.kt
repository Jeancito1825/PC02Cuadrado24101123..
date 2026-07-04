package com.example.pc02cuadrado24101123.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pc02cuadrado24101123.repository.ConversionRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(
    repository: ConversionRepository,
    onLogout: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    var monto by remember { mutableStateOf("") }
    var monedaOrigen by remember { mutableStateOf("USD") }
    var monedaDestino by remember { mutableStateOf("PEN") }
    var resultado by remember { mutableDoubleStateOf(0.0) }
    var isLoading by remember { mutableStateOf(false) }
    
    val currencies = listOf("USD", "EUR", "PEN", "GBP", "JPY")
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Tasas de ejemplo (Práctica Calificada)
    val rates = mapOf(
        "USD" to 3.75,
        "EUR" to 4.05,
        "PEN" to 1.0,
        "GBP" to 4.75,
        "JPY" to 0.025
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Conversor Pro", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = monto,
                onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) monto = it },
                label = { Text("Monto") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            CurrencyDropdown("Moneda Origen", monedaOrigen, currencies) { monedaOrigen = it }
            Spacer(modifier = Modifier.height(8.dp))
            CurrencyDropdown("Moneda Destino", monedaDestino, currencies) { monedaDestino = it }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val amount = monto.toDoubleOrNull() ?: 0.0
                    if (amount <= 0) return@Button
                    
                    val rateOrigen = rates[monedaOrigen] ?: 1.0
                    val rateDestino = rates[monedaDestino] ?: 1.0
                    
                    resultado = (amount * rateOrigen) / rateDestino
                    
                    isLoading = true
                    scope.launch {
                        val success = repository.saveConversion(amount, monedaOrigen, monedaDestino, resultado)
                        isLoading = false
                        if (success) {
                            snackbarHostState.showSnackbar("Conversión guardada en Firestore")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && monto.isNotEmpty()
            ) {
                Text(if (isLoading) "Procesando..." else "Convertir y Guardar")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onNavigateToHistory,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver Historial")
            }

            if (resultado > 0) {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Resultado Final:", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "%.2f %s".format(resultado, monedaDestino),
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            
            TextButton(onClick = onLogout) {
                Text("Cerrar Sesión", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
