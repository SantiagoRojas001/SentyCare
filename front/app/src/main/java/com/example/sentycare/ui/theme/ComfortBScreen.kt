package com.example.sentycare

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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

// ─── Modelo de datos ─────────────────────────────────────────────────────────

data class ComfortBCategory(
    val title: String,
    val options: List<Pair<Int, String>>
)

val COMFORT_B_CATEGORIES = listOf(
    ComfortBCategory(
        title = "Nivel de conciencia",
        options = listOf(
            1 to "Profundamente dormido",
            2 to "Ligeramente dormido",
            3 to "Somnoliento",
            4 to "Despierto y alerta",
            5 to "Hiperalerta"
        )
    ),
    ComfortBCategory(
        title = "Calma – Agitación",
        options = listOf(
            1 to "Calma",
            2 to "Ligera ansiedad",
            3 to "Ansiedad",
            4 to "Mucha ansiedad",
            5 to "Pánico"
        )
    ),
    ComfortBCategory(
        title = "Respuesta respiratoria",
        options = listOf(
            1 to "No respiración espontánea",
            2 to "Respiración espontánea sin ruidos",
            3 to "Tos ocasional o resistencia",
            4 to "Respira activamente contra respirador",
            5 to "Lucha contra respirador / atragantamiento"
        )
    ),
    ComfortBCategory(
        title = "Movimientos físicos",
        options = listOf(
            1 to "Ausencia de movimientos",
            2 to "Movimientos ocasionales",
            3 to "Movimientos frecuentes",
            4 to "Movimientos vigorosos torso y cabeza",
            5 to "Movimientos vigorosos extremidades y tronco"
        )
    ),
    ComfortBCategory(
        title = "Tono muscular",
        options = listOf(
            1 to "Musculatura totalmente relajada",
            2 to "Reducción del tono muscular",
            3 to "Tono muscular normal",
            4 to "Tono muscular aumentado",
            5 to "Rigidez muscular extrema"
        )
    ),
    ComfortBCategory(
        title = "Tensión facial",
        options = listOf(
            1 to "Músculos faciales relajados",
            2 to "Tono muscular facial normal",
            3 to "Tensión en algunos músculos (no mantenida)",
            4 to "Tensión en todos los músculos (mantenida)",
            5 to "Tensión extrema, haciendo muecas"
        )
    )
)

// ─── Lógica de interpretación ─────────────────────────────────────────────────

data class ComfortBResult(
    val label: String,
    val color: Color,
    val recommendations: List<String>,
    val rangeLabel: String
)

fun interpretComfortB(total: Int): ComfortBResult = when {
    total < 10 -> ComfortBResult(
        label = "SOBRESEDACIÓN",
        color = Color(0xFF9C27B0),
        recommendations = listOf(
            "Reducir dosis de sedantes",
            "Evaluar posible suspensión temporal de sedación",
            "Vigilar función respiratoria"
        ),
        rangeLabel = "<10"
    )
    total <= 12 -> ComfortBResult(
        label = "SEDACIÓN PROFUNDA",
        color = Color(0xFF2196F3),
        recommendations = listOf(
            "Considerar reducción gradual de sedación",
            "Monitorear nivel de conciencia",
            "Evaluar necesidad clínica de sedación profunda"
        ),
        rangeLabel = "10-12"
    )
    total <= 17 -> ComfortBResult(
        label = "SEDACIÓN ADECUADA",
        color = Color(0xFF4CAF50),
        recommendations = listOf(
            "Mantener dosis actual de sedación",
            "Continuar monitoreo cada 2 horas",
            "Objetivo terapéutico alcanzado"
        ),
        rangeLabel = "13-17"
    )
    total <= 22 -> ComfortBResult(
        label = "SEDACIÓN INSUFICIENTE",
        color = Color(0xFFFFC107),
        recommendations = listOf(
            "Aumentar dosis de sedación",
            "Considerar agregar otro sedante",
            "Evaluar causas de agitación"
        ),
        rangeLabel = "18-22"
    )
    else -> ComfortBResult(
        label = "MUY INSUFICIENTE",
        color = Color(0xFFF44336),
        recommendations = listOf(
            "Ajuste urgente de analgosedación",
            "Evaluar dolor como causa subyacente",
            "Considerar rescate inmediato",
            "Verificar síndrome de abstinencia"
        ),
        rangeLabel = ">22"
    )
}

// ─── Pantalla principal ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComfortBScreen(
    patient: Patient,
    onBackClick: () -> Unit = {},
    onNewEvaluation: () -> Unit = {},
    onHomeClick: () -> Unit = {}
) {
    var step by remember { mutableIntStateOf(0) }
    val scores = remember { mutableStateListOf<Int?>(null, null, null, null, null, null) }
    val totalScore = scores.filterNotNull().sum()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            step < 6 -> "COMFORT B"
                            step == 6 -> "Resumen"
                            else -> "Resultado"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        when {
                            step == 0 -> onBackClick()
                            step <= 6 -> step--
                            else -> step = 0
                        }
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
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            label = "comfort_step"
        ) { currentStep ->
            when {
                currentStep < 6 -> CategoryStep(
                    stepIndex = currentStep,
                    category = COMFORT_B_CATEGORIES[currentStep],
                    selectedScore = scores[currentStep],
                    totalSteps = 6,
                    onSelect = { score -> scores[currentStep] = score },
                    onNext = { if (scores[currentStep] != null) step = if (currentStep == 5) 6 else currentStep + 1 }
                )
                currentStep == 6 -> SummaryStep(
                    scores = scores.toList(),
                    categories = COMFORT_B_CATEGORIES,
                    total = totalScore,
                    onVerResult = { step = 7 }
                )
                else -> ResultStep(
                    total = totalScore,
                    onNewEvaluation = {
                        scores.replaceAll { null }
                        step = 0
                        onNewEvaluation()
                    },
                    onHome = onHomeClick
                )
            }
        }
    }
}

// ─── Paso: Categoría ──────────────────────────────────────────────────────────

@Composable
fun CategoryStep(
    stepIndex: Int,
    category: ComfortBCategory,
    selectedScore: Int?,
    totalSteps: Int,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        LinearProgressIndicator(
            progress = { (stepIndex + 1f) / totalSteps },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = DarkBlue,
            trackColor = Color(0xFFE0E0E0)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(
                text = "${stepIndex + 1}. ${category.title}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Seleccione el nivel observado", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(20.dp))

            category.options.forEach { (score, description) ->
                val isSelected = selectedScore == score
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { onSelect(score) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DarkBlue.copy(alpha = 0.08f) else Color.White
                    ),
                    border = if (isSelected)
                        androidx.compose.foundation.BorderStroke(2.dp, DarkBlue)
                    else
                        androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(optionColor(score)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = score.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = description,
                            fontSize = 15.sp,
                            color = if (isSelected) DarkBlue else Color.Black,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Button(
                onClick = onNext,
                enabled = selectedScore != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBlue,
                    disabledContainerColor = LightGray
                )
            ) {
                Text(
                    text = if (stepIndex == 5) "Ver resumen →" else "Siguiente →",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ─── Paso: Resumen ────────────────────────────────────────────────────────────

@Composable
fun SummaryStep(
    scores: List<Int?>,
    categories: List<ComfortBCategory>,
    total: Int,
    onVerResult: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text("Resumen de evaluación", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    categories.forEachIndexed { index, category ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = category.title, fontSize = 15.sp, color = Color.DarkGray, modifier = Modifier.weight(1f))
                            Text(text = scores[index]?.toString() ?: "-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
                        }
                        if (index < categories.size - 1) HorizontalDivider(color = Color(0xFFF0F0F0))
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFDDDDDD), thickness = 1.5.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PUNTAJE TOTAL", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
                        Text(total.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkBlue)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Button(
                onClick = onVerResult,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MediumBlue)
            ) {
                Text("Ver resultado →", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ─── Paso: Resultado ──────────────────────────────────────────────────────────

@Composable
fun ResultStep(
    total: Int,
    onNewEvaluation: () -> Unit,
    onHome: () -> Unit
) {
    val result = interpretComfortB(total)
    val ranges = listOf(
        Triple("<10",   "Sobre",        Color(0xFF9C27B0)),
        Triple("10-12", "Profunda",     Color(0xFF2196F3)),
        Triple("13-17", "Adecuada",     Color(0xFF4CAF50)),
        Triple("18-22", "Insuficiente", Color(0xFFFFC107)),
        Triple(">22",   "Muy Insuf.",   Color(0xFFF44336))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F8))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(120.dp).clip(CircleShape).background(result.color),
            contentAlignment = Alignment.Center
        ) {
            Text(total.toString(), fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(result.color.copy(alpha = 0.15f))
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(result.label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = result.color, textAlign = TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(24.dp))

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
                    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                        Text("•", color = result.color, fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp, top = 1.dp))
                        Text(rec, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Referencia de rangos:", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ranges.forEach { (range, label, color) ->
                val isActive = result.rangeLabel == range
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = if (isActive) 1f else 0.35f))
                        .then(if (isActive) Modifier.border(2.dp, Color.White, RoundedCornerShape(8.dp)) else Modifier)
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(range, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                        Text(label, fontSize = 9.sp, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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

// ─── Helper de colores ────────────────────────────────────────────────────────

fun optionColor(score: Int): Color = when (score) {
    1 -> Color(0xFF4CAF50)
    2 -> Color(0xFF8BC34A)
    3 -> Color(0xFFFFC107)
    4 -> Color(0xFFFF9800)
    5 -> Color(0xFFF44336)
    else -> Color.Gray
}