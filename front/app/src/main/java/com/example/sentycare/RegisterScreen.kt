package com.example.sentycare

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sentycare.ui.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBackClick: () -> Unit = {},
    onCancelClick: () -> Unit = {},
    onRegisterClick: (Patient) -> Unit = {}
) {
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    val generos = listOf("Masculino", "Femenino")
    var generoExpanded by remember { mutableStateOf(false) }
    var noDoc by remember { mutableStateOf("") }
    var docError by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }
    var rh by remember { mutableStateOf("") }
    val tiposDeSangre = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    var rhExpanded by remember { mutableStateOf(false) }
    var numeroCama by remember { mutableStateOf("") }
    var diagnostico by remember { mutableStateOf("") }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            fechaNacimiento = "%02d/%02d/%04d".format(dayOfMonth, month + 1, year)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val formValid = nombre.isNotBlank() && apellido.isNotBlank() &&
            genero.isNotBlank() && noDoc.length == 10 &&
            fechaNacimiento.isNotBlank() && rh.isNotBlank() &&
            numeroCama.isNotBlank() && diagnostico.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Registrar Paciente",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBlue)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Nombre — solo letras
            FormField(
                label = "Nombre *",
                value = nombre,
                onValueChange = { if (it.all { c -> c.isLetter() || c.isWhitespace() }) nombre = it },
                placeholder = "Ej: Juan Daniel",
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Apellido — solo letras
            FormField(
                label = "Apellido *",
                value = apellido,
                onValueChange = { if (it.all { c -> c.isLetter() || c.isWhitespace() }) apellido = it },
                placeholder = "Ej: Pérez García",
                keyboardType = KeyboardType.Text
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Género dropdown
            Text(
                text = "Género *",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(6.dp))
            ExposedDropdownMenuBox(
                expanded = generoExpanded,
                onExpandedChange = { generoExpanded = !generoExpanded }
            ) {
                OutlinedTextField(
                    value = genero,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text(text = "Seleccionar", color = LightGray) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = generoExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = LightGray,
                        focusedBorderColor = DarkBlue
                    )
                )
                ExposedDropdownMenu(
                    expanded = generoExpanded,
                    onDismissRequest = { generoExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    generos.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(text = tipo, color = Color.Black) },
                            onClick = { genero = tipo; generoExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Número de documento — TI: exactamente 10 dígitos
            Text(
                text = "Número de documento (TI) *",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = noDoc,
                onValueChange = {
                    if (it.all { c -> c.isDigit() } && it.length <= 10) {
                        noDoc = it
                        docError = when {
                            it.length < 10 -> "La Tarjeta de Identidad debe tener 10 dígitos"
                            else -> ""
                        }
                    }
                },
                placeholder = { Text(text = "10 dígitos", color = LightGray) },
                isError = docError.isNotEmpty(),
                supportingText = {
                    if (docError.isNotEmpty()) {
                        Text(text = docError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    } else if (noDoc.isNotEmpty()) {
                        Text(text = "${noDoc.length}/10", color = LightGray, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = LightGray,
                    focusedBorderColor = DarkBlue
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Fecha de nacimiento
            Text(
                text = "Fecha de nacimiento *",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = fechaNacimiento,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text(text = "dd/mm/yyyy", color = LightGray) },
                trailingIcon = {
                    IconButton(onClick = { datePickerDialog.show() }) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "Seleccionar fecha",
                            tint = DarkBlue
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = LightGray,
                    focusedBorderColor = DarkBlue
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tipo de sangre / RH dropdown
            Text(
                text = "Tipo de sangre *",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(6.dp))
            ExposedDropdownMenuBox(
                expanded = rhExpanded,
                onExpandedChange = { rhExpanded = !rhExpanded }
            ) {
                OutlinedTextField(
                    value = rh,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text(text = "Ej: O+", color = LightGray) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rhExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = LightGray,
                        focusedBorderColor = DarkBlue
                    )
                )
                ExposedDropdownMenu(
                    expanded = rhExpanded,
                    onDismissRequest = { rhExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    tiposDeSangre.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(text = tipo, color = Color.Black) },
                            onClick = { rh = tipo; rhExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FormField(
                label = "Número de cama *",
                value = numeroCama,
                onValueChange = { numeroCama = it },
                placeholder = "Ej: Cama 5"
            )

            Spacer(modifier = Modifier.height(16.dp))

            FormField(
                label = "Diagnóstico principal *",
                value = diagnostico,
                onValueChange = { diagnostico = it },
                placeholder = "Ej: Neumonía severa"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(DarkBlue)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = DarkBlue
                    )
                ) {
                    Text(text = "Cancelar", color = DarkBlue, fontWeight = FontWeight.Medium)
                }

                Button(
                    onClick = {
                        if (formValid) {
                            onRegisterClick(
                                Patient(
                                    nombre = nombre,
                                    apellido = apellido,
                                    genero = genero,
                                    noDoc = noDoc,
                                    fechaNacimiento = fechaNacimiento,
                                    rh = rh,
                                    numeroCama = numeroCama,
                                    diagnostico = diagnostico
                                )
                            )
                        }
                    },
                    enabled = formValid,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkBlue,
                        disabledContainerColor = LightGray
                    )
                ) {
                    Text(text = "Registrar", color = Color.White, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Text(
        text = label,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = DarkBlue
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = LightGray) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = LightGray,
            focusedBorderColor = DarkBlue
        )
    )
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen()
}