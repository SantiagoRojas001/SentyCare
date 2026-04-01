package com.example.sentycare

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sentycare.ui.theme.*

// ─── Modelo de datos ──────────────────────────────────────────────────────────

data class RassOption(
    val score: Int,
    val term: String,
    val description: String
)

val RASS_OPTIONS = listOf(
    RassOption(+4, "Combativo",         "Peligro inmediato para el personal"),
    RassOption(+3, "Muy agitado",       "Se retira tubos o catéteres, comportamiento agresivo"),
    RassOption(+2, "Agitado",           "Movimientos frecuentes sin propósito"),
    RassOption(+1, "Intranquilo",       "Ansioso pero sin movimientos agresivos"),
    RassOption( 0, "Alerta y calmado",  "Estado ideal de sedación"),
    RassOption(-1, "Somnoliento",       "Se mantiene despierto (>10 seg) con contacto visual al llamado"),
    RassOption(-2, "Sedación ligera",   "Brevemente despierta con contacto visual (<10 seg)"),
    RassOption(-3, "Sedación moderada", "Algún movimiento pero sin contacto visual al llamado"),
    RassOption(-4, "Sedación profunda", "No respuesta a la voz, sí a estimulación física"),
    RassOption(-5, "No despierta",      "Ninguna respuesta a voz ni a estimulación física")
)

// ─── Lógica de interpretación ─────────────────────────────────────────────────

data class RassResult(
    val label: String,
    val color: Color,
    val recommendations: List<String>,
    val alert: String? = null
)

fun interpretRass(score: Int): RassResult = when {
    score >= 4 -> RassResult(
        label = "AGITACIÓN EXTREMA",
        color = Color(0xFFB71C1C),
        recommendations = listOf(
            "Intervención urgente de sedación",
            "Garantizar seguridad del paciente y del personal",
            "Evaluar causa subyacente (dolor, delirio, abstinencia)",
            "Considerar rescate de sedación inmediato"
        )
    )
    score == 3 -> RassResult(
        label = "MUY AGITADO",
        color = Color(0xFFF44336),
        recommendations = listOf(
            "Aumentar dosis de sedación",
            "Verificar y asegurar vías y catéteres",
            "Evaluar dolor como causa de agitación",
            "Considerar Dexmedetomidina o Midazolam de rescate"
        )
    )
    score == 2 -> RassResult(
        label = "AGITADO",
        color = Color(0xFFFF7043),
        recommendations = listOf(
            "Optimizar analgosedación",
            "Evaluar causas reversibles de agitación",
            "Medidas no farmacológicas: presencia familiar, musicoterapia",
            "Considerar ajuste de sedante"
        )
    )
    score == 1 -> RassResult(
        label = "INTRANQUILO",
        color = Color(0xFFFF9800),
        recommendations = listOf(
            "Monitorear estrechamente",
            "Evaluar nivel de dolor (EVA / FLACC)",
            "Optimizar entorno: reducir ruido, luz adecuada",
            "Presencia del cuidador si es posible"
        )
    )
    score == 0 -> RassResult(
        label = "ALERTA Y CALMADO",
        color = Color(0xFF4CAF50),
        recommendations = listOf(
            "Estado óptimo — mantener manejo actual",
            "Continuar monitoreo cada 2 horas",
            "Evaluar posibilidad de destete de sedación si aplica"
        )
    )
    score == -1 -> RassResult(
        label = "SOMNOLIENTO",
        color = Color(0xFF8BC34A),
        recommendations = listOf(
            "Nivel aceptable para algunos escenarios clínicos",
            "Evaluar si el objetivo de sedación ha sido alcanzado",
            "Monitorear respuesta a estímulos verbales"
        )
    )
    score == -2 -> RassResult(
        label = "SEDACIÓN LIGERA",
        color = Color(0xFF2196F3),
        recommendations = listOf(
            "Verificar que el objetivo de sedación corresponda",
            "Evaluar ERT/SBT si aplica (COMFORT-B 11-22 / RASS 0 a -3)",
            "Monitorear patrón respiratorio"
        )
    )
    score == -3 -> RassResult(
        label = "SEDACIÓN MODERADA",
        color = Color(0xFF1976D2),
        recommendations = listOf(
            "Revisar necesidad clínica de sedación moderada",
            "Considerar reducción gradual si condición lo permite",
            "Vigilar función respiratoria y hemodinámica"
        )
    )
    score == -4 -> RassResult(
        label = "SEDACIÓN PROFUNDA",
        color = Color(0xFF7B1FA2),
        recommendations = listOf(
            "Verificar indicación clínica (SDRA severo, prono, aumento PIC)",
            "No realizar evaluación de delirio en este nivel",
            "Reevaluar en próximo turno"
        ),
        alert = "RASS -4 o -5 → PARE evaluación de delirio y REEVALÚE más tarde"
    )
    else -> RassResult(
        label = "NO DESPIERTA",
        color = Color(0xFF4A148C),
        recommendations = listOf(
            "Sedación máxima — verificar indicación estricta",
            "No realizar evaluación de delirio",
            "Monitoreo continuo de signos vitales",
            "Evaluar reducción de sedación si es posible"
        ),
        alert = "RASS -4 o -5 → PARE evaluación de delirio y REEVALÚE más tarde"
    )
}

fun rassColor(score: Int): Color = when {
    score >= 3  -> Color(0xFFF44336)
    score == 2  -> Color(0xFFFF7043)
    score == 1  -> Color(0xFFFF9800)
    score == 0  -> Color(0xFF4CAF50)
    score == -1 -> Color(0xFF8BC34A)
    score == -2 -> Color(0xFF2196F3)
    score == -3 -> Color(0xFF1976D2)
    score == -4 -> Color(0xFF7B1FA2)
    else        -> Color(0xFF4A148C)
}

// ─── Pantalla principal ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RassScreen(
    patient: Patient,
    onBackClick: () -> Unit = {},
    onNewEvaluation: () -> Unit = {},
    onHomeClick: () -> Unit = {}
) {
    var selectedScore by remember { mutableStateOf<Int?>(null) }
    var showResult by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (showResult) "Resultado RASS" else "Escala RASS",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (showResult) showResult = false else onBackClick()
                    }) {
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
        if (!showResult) {
            RassSelectionStep(
                selectedScore = selectedScore,
                onSelect = { selectedScore = it },
                onEvaluate = { if (selectedScore != null) showResult = true },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            selectedScore?.let { score ->
                RassResultStep(
                    score = score,
                    onNewEvaluation = {
                        selectedScore = null
                        showResult = false
                        onNewEvaluation()
                    },
                    onHome = onHomeClick,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

// ─── Paso: Selección ─────────────────────────────────────────────────────────

@Composable
fun RassSelectionStep(
    selectedScore: Int?,
    onSelect: (Int) -> Unit,
    onEvaluate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Agitación – Sedación",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Seleccione el estado observado en el paciente",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Leyenda +/0/-
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendChip(label = "+4 a +1", description = "Agitación", color = Color(0xFFFF9800))
                LegendChip(label = "0", description = "Óptimo", color = Color(0xFF4CAF50))
                LegendChip(label = "-1 a -5", description = "Sedación", color = Color(0xFF2196F3))
            }

            Spacer(modifier = Modifier.height(16.dp))

            RASS_OPTIONS.forEach { option ->
                val isSelected = selectedScore == option.score
                val chipColor = rassColor(option.score)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onSelect(option.score) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) chipColor.copy(alpha = 0.10f) else Color.White
                    ),
                    border = if (isSelected)
                        androidx.compose.foundation.BorderStroke(2.dp, chipColor)
                    else
                        androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Badge con puntaje
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(chipColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (option.score > 0) "+${option.score}" else option.score.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.term,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) chipColor else DarkBlue
                            )
                            Text(
                                text = option.description,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Button(
                onClick = onEvaluate,
                enabled = selectedScore != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBlue,
                    disabledContainerColor = LightGray
                )
            ) {
                Text(
                    text = "Ver resultado →",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ─── Paso: Resultado ─────────────────────────────────────────────────────────

@Composable
fun RassResultStep(
    score: Int,
    onNewEvaluation: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val result = interpretRass(score)
    val scoreLabel = if (score > 0) "+$score" else score.toString()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F8))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Círculo con puntaje
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(result.color),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = scoreLabel,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Término clínico
        val option = RASS_OPTIONS.first { it.score == score }
        Text(
            text = option.term,
            fontSize = 14.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Etiqueta del nivel
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(result.color.copy(alpha = 0.15f))
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = result.label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = result.color,
                textAlign = TextAlign.Center
            )
        }

        // Alerta clínica si aplica (RASS -4 / -5)
        result.alert?.let { alertText ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("⚠️", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = alertText,
                        fontSize = 13.sp,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recomendaciones
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Recomendación", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
                Spacer(modifier = Modifier.height(12.dp))
                result.recommendations.forEach { rec ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("•", color = result.color, fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp, top = 1.dp))
                        Text(rec, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Escala visual de referencia
        Text(
            text = "Referencia de rangos:",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Fila compacta de todos los niveles RASS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            RASS_OPTIONS.forEach { option ->
                val isActive = option.score == score
                val chipColor = rassColor(option.score)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(chipColor.copy(alpha = if (isActive) 1f else 0.35f))
                        .then(
                            if (isActive) Modifier.border(2.dp, Color.White, RoundedCornerShape(6.dp))
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (option.score > 0) "+${option.score}" else option.score.toString(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onNewEvaluation,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, DarkBlue),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = DarkBlue)
            ) {
                Text("Nueva evaluación", color = DarkBlue, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
            Button(
                onClick = onHome,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MediumBlue)
            ) {
                Text("Ir a Inicio", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

// ─── Helper: chip de leyenda ──────────────────────────────────────────────────

@Composable
fun RowScope.LegendChip(label: String, description: String, color: Color) {
    Row(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = description, fontSize = 10.sp, color = Color.Gray)
        }
    }
}