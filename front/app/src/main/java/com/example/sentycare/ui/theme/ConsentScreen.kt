package com.example.sentycare

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sentycare.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsentScreen(
    patient: Patient,
    onBackClick: () -> Unit = {},
    onConsentAccepted: () -> Unit = {}
) {
    val context = LocalContext.current

    // Campos firma con datos personales
    var signerName by remember { mutableStateOf("") }
    var tipoDoc by remember { mutableStateOf("") }
    var tipoDocExpanded by remember { mutableStateOf(false) }
    val tiposDoc = listOf("Cédula de Ciudadanía", "Cédula de Extranjería", "Pasaporte")
    var noDoc by remember { mutableStateOf("") }
    var docError by remember { mutableStateOf("") }
    var signerRelation by remember { mutableStateOf("") }
    val relation = listOf("Madre", "Padre", "Acudiente")
    var relationExpanded by remember { mutableStateOf(false) }

    // Trazos del canvas de firma
    val paths = remember { mutableStateListOf<Path>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }
    var hasDrawnSignature by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    // Validación documento según tipo
    val docValid = when (tipoDoc) {
        "Cédula de Ciudadanía" -> noDoc.length in 6..10
        "Cédula de Extranjería" -> noDoc.length in 6..10
        "Pasaporte" -> noDoc.length in 5..9
        else -> false
    }

    val canProceed = hasDrawnSignature &&
            signerName.isNotBlank() &&
            tipoDoc.isNotBlank() &&
            docValid &&
            signerRelation.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Consentimiento Informado",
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Tarjeta paciente
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FB)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = DarkBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Paciente: ${patient.nombre} ${patient.apellido}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlue
                        )
                        Text(
                            text = "${patient.fechaNacimiento} • ${patient.numeroCama}",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Declaración de Consentimiento",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Texto del consentimiento
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Por medio del presente documento, yo, como responsable legal del paciente mencionado, declaro que:",
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ConsentBullet("He sido informado(a) sobre los procedimientos de evaluación de sedación y dolor que se realizarán al paciente.")
                    ConsentBullet("Comprendo que estas evaluaciones son necesarias para el adecuado monitoreo y tratamiento del paciente en la Unidad de Cuidados Intensivos Pediátricos.")
                    ConsentBullet("Autorizo al personal médico y de enfermería a realizar las evaluaciones necesarias mediante las escalas COMFORT B, RASS, FLACC y FACES según corresponda.")
                    ConsentBullet("He tenido la oportunidad de hacer preguntas y todas mis dudas han sido resueltas satisfactoriamente.")
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Otorgo mi consentimiento de manera voluntaria y consciente.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkBlue,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Marco legal
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4F8)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Marco Legal — Tratamiento de Datos",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LegalLink(
                        text = "Ley 1581 de 2012 — Protección de Datos Personales",
                        url = "https://www.funcionpublica.gov.co/eva/gestornormativo/norma.php?i=49981",
                        context = context
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LegalLink(
                        text = "Ley 1273 de 2009 — Delitos Informáticos",
                        url = "https://www.funcionpublica.gov.co/eva/gestornormativo/norma.php?i=34492",
                        context = context
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Datos del responsable ---
            Text(
                text = "Datos del responsable *",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Todos los campos son obligatorios",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Nombre — solo letras
            ConsentFormField(
                label = "Nombre completo *",
                value = signerName,
                onValueChange = {
                    if (it.all { c -> c.isLetter() || c.isWhitespace() }) signerName = it
                },
                placeholder = "Ej: María García López"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tipo de documento + número en fila
            Text(
                text = "Documento de identidad *",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Dropdown tipo documento — ocupa 45% del ancho
                ExposedDropdownMenuBox(
                    expanded = tipoDocExpanded,
                    onExpandedChange = { tipoDocExpanded = !tipoDocExpanded },
                    modifier = Modifier.weight(0.45f)
                ) {
                    OutlinedTextField(
                        value = when (tipoDoc) {
                            "Cédula de Ciudadanía" -> "CC"
                            "Cédula de Extranjería" -> "CE"
                            "Pasaporte" -> "PA"
                            else -> ""
                        },
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text(text = "Tipo", color = LightGray, fontSize = 14.sp) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = tipoDocExpanded)
                        },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedBorderColor = LightGray,
                            focusedBorderColor = DarkBlue
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = tipoDocExpanded,
                        onDismissRequest = { tipoDocExpanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        tiposDoc.forEach { tipo ->
                            DropdownMenuItem(
                                text = { Text(text = tipo, color = Color.Black, fontSize = 14.sp) },
                                onClick = {
                                    tipoDoc = tipo
                                    noDoc = ""
                                    docError = ""
                                    tipoDocExpanded = false
                                }
                            )
                        }
                    }
                }

                // Campo número documento — ocupa 55% del ancho
                Column(modifier = Modifier.weight(0.55f)) {
                    OutlinedTextField(
                        value = noDoc,
                        onValueChange = { input ->
                            val maxLen = if (tipoDoc == "Pasaporte") 9 else 10
                            if (input.all { c -> c.isLetterOrDigit() } && input.length <= maxLen) {
                                noDoc = input
                                docError = when {
                                    tipoDoc.isEmpty() -> "Seleccione tipo"
                                    tipoDoc == "Pasaporte" && input.length < 5 -> "Mínimo 5 caracteres"
                                    tipoDoc != "Pasaporte" && input.length < 6 -> "Mínimo 6 dígitos"
                                    else -> ""
                                }
                            }
                        },
                        enabled = tipoDoc.isNotBlank(),
                        placeholder = {
                            Text(
                                text = when (tipoDoc) {
                                    "Pasaporte" -> "5-9 caracteres"
                                    else -> "6-10 dígitos"
                                },
                                color = LightGray,
                                fontSize = 13.sp
                            )
                        },
                        isError = docError.isNotEmpty(),
                        supportingText = {
                            if (docError.isNotEmpty()) {
                                Text(text = docError, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                            } else if (noDoc.isNotEmpty()) {
                                Text(text = "${noDoc.length}", color = LightGray, fontSize = 11.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            disabledContainerColor = Color(0xFFF5F5F5),
                            unfocusedBorderColor = LightGray,
                            focusedBorderColor = DarkBlue
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Parentesco dropdown
            Text(
                text = "Parentesco con el paciente *",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(6.dp))
            ExposedDropdownMenuBox(
                expanded = relationExpanded,
                onExpandedChange = { relationExpanded = !relationExpanded }
            ) {
                OutlinedTextField(
                    value = signerRelation,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text(text = "Seleccionar", color = LightGray) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = relationExpanded)
                    },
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
                    expanded = relationExpanded,
                    onDismissRequest = { relationExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    relation.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(text = tipo, color = Color.Black) },
                            onClick = { signerRelation = tipo; relationExpanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Firma con dedo ---
            Text(
                text = "Firma del responsable *",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Dibuje su firma dentro del recuadro",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .border(1.dp, LightGray, RoundedCornerShape(8.dp))
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .onGloballyPositioned { coordinates ->
                        canvasSize = coordinates.size
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val clampedOffset = Offset(
                                    offset.x.coerceIn(0f, canvasSize.width.toFloat()),
                                    offset.y.coerceIn(0f, canvasSize.height.toFloat())
                                )
                                currentPath = Path().apply { moveTo(clampedOffset.x, clampedOffset.y) }
                                hasDrawnSignature = true
                            },
                            onDrag = { change, _ ->
                                currentPath?.let { path ->
                                    val clampedX = change.position.x.coerceIn(0f, canvasSize.width.toFloat())
                                    val clampedY = change.position.y.coerceIn(0f, canvasSize.height.toFloat())
                                    path.lineTo(clampedX, clampedY)
                                    paths.add(Path().apply { addPath(path) })
                                    if (paths.size > 1) paths.removeAt(paths.size - 2)
                                }
                            },
                            onDragEnd = {
                                currentPath?.let { path ->
                                    paths.add(Path().apply { addPath(path) })
                                }
                                currentPath = null
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    paths.forEach { path ->
                        drawPath(path = path, color = DarkBlue, style = Stroke(width = 3f))
                    }
                    currentPath?.let { path ->
                        drawPath(path = path, color = DarkBlue, style = Stroke(width = 3f))
                    }
                }
                if (!hasDrawnSignature) {
                    Text(
                        text = "Firme aquí",
                        color = LightGray,
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = {
                    paths.clear()
                    currentPath = null
                    hasDrawnSignature = false
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(text = "Borrar firma", color = Color.Gray, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Botón confirmar
            Button(
                onClick = onConsentAccepted,
                enabled = canProceed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBlue,
                    disabledContainerColor = LightGray
                )
            ) {
                Text(
                    text = "Confirmar Consentimiento",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ConsentBullet(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            color = DarkBlue,
            fontSize = 14.sp,
            modifier = Modifier.padding(end = 8.dp, top = 1.dp)
        )
        Text(text = text, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
    }
}

@Composable
fun LegalLink(text: String, url: String, context: android.content.Context) {
    TextButton(
        onClick = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        },
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = "🔗 $text",
            fontSize = 13.sp,
            color = MediumBlue,
            textDecoration = TextDecoration.Underline
        )
    }
}

@Composable
fun ConsentFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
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
fun ConsentScreenPreview() {
    ConsentScreen(
        patient = Patient(
            nombre = "Arturo",
            apellido = "García",
            genero = "Masculino",
            noDoc = "1234567890",
            fechaNacimiento = "01/03/2020",
            rh = "O+",
            numeroCama = "Cama 5",
            diagnostico = "Neumonía severa"
        )
    )
}