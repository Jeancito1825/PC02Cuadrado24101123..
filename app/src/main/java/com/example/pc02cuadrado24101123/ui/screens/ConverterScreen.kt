package com.example.pc02cuadrado24101123.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pc02cuadrado24101123.repository.ConversionRepository
import kotlinx.coroutines.launch

import com.example.pc02cuadrado24101123.network.ExchangeRateApi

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
    
    // Estado para tasas de cambio dinámicas
    var rates by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    var currencies by remember { mutableStateOf(listOf("USD", "PEN", "EUR")) }
    val api = remember { ExchangeRateApi.create() }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Cargar tasas al iniciar la pantalla
    LaunchedEffect(Unit) {
        try {
            val response = api.getLatestRates("USD")
            rates = response.rates
            currencies = response.rates.keys.toList().sorted()
        } catch (e: Exception) {
            // Fallback en caso de error
            rates = mapOf("USD" to 1.0, "PEN" to 3.75, "EUR" to 0.92)
        }
    }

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
                    if (amount <= 0 || rates.isEmpty()) return@Button
                    
                    val rateOrigen = rates[monedaOrigen] ?: 1.0
                    val rateDestino = rates[monedaDestino] ?: 1.0
                    
                    // Cálculo ajustado para tasas dinámicas (Base USD)
                    resultado = (amount / rateOrigen) * rateDestino
                    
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
                enabled = !isLoading && monto.isNotEmpty() && rates.isNotEmpty()
            ) {
                Text(if (isLoading) "Cargando tasas..." else "Convertir y Guardar")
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
