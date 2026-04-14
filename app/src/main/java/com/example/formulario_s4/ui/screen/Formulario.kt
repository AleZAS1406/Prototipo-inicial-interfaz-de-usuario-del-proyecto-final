package com.example.formulario_s4.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FormularioScreen() {
    // Estados del formulario
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var producto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    

    var isLoading by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Validacion
    val nombreError = nombre.isNotEmpty() && nombre.length < 3
    val telefonoError = telefono.isNotEmpty() && (!telefono.all { it.isDigit() } || telefono.length < 8)
    val cantidadError = cantidad.isNotEmpty() && (cantidad.toIntOrNull() == null || cantidad.toInt() <= 0)

    //Botón de envío
    val isFormValid = nombre.length >= 3 &&
            telefono.all { it.isDigit() } && telefono.length >= 8 &&
            direccion.isNotBlank() &&
            producto.isNotBlank() &&
            (cantidad.toIntOrNull() ?: 0) > 0 &&
            !isLoading

    fun limpiarFormulario() {
        nombre = ""
        telefono = ""
        direccion = ""
        producto = ""
        cantidad = ""
        notas = ""
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Registro de Pedido",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            // Nombre del cliente
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del cliente *") },
                modifier = Modifier.fillMaxWidth(),
                isError = nombreError,
                supportingText = {
                    if (nombreError) Text("Mínimo 3 caracteres")
                }
            )

            // Teléfono
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = telefonoError,
                supportingText = {
                    if (telefonoError) Text("Solo números, mínimo 8 dígitos")
                }
            )

            // Dirección
            OutlinedTextField(
                value = direccion,
                onValueChange = { direccion = it },
                label = { Text("Dirección *") },
                modifier = Modifier.fillMaxWidth(),
                isError = direccion.isEmpty() && nombre.isNotEmpty() // Ejemplo simple de validación visual
            )

            // Producto
            OutlinedTextField(
                value = producto,
                onValueChange = { producto = it },
                label = { Text("Producto *") },
                modifier = Modifier.fillMaxWidth()
            )

            // Cantidad
            OutlinedTextField(
                value = cantidad,
                onValueChange = { cantidad = it },
                label = { Text("Cantidad *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = cantidadError,
                supportingText = {
                    if (cantidadError) Text("Debe ser mayor a 0")
                }
            )

            // Notas adicionales
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas adicionales (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(50.dp))
                Text("Enviando pedido...", style = MaterialTheme.typography.bodyMedium)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { limpiarFormulario() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Limpiar")
                    }
                    
                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                // Simulación de envío con Coroutines
                                delay(2000) 
                                isLoading = false
                                snackbarHostState.showSnackbar("¡Pedido enviado correctamente!")
                                limpiarFormulario()
                            }
                        },
                        enabled = isFormValid,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Enviar")
                    }
                }
            }
        }
    }
}
