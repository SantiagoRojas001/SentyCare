package com.example.sentycare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.sentycare.ui.theme.SentyCareTheme
import com.example.sentycare.ui.screens.* // Asegúrate de tener este import para las pantallas

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SentyCareTheme {
                // 1. Cambiamos el estado inicial de "home" a "login"
                var currentScreen by remember { mutableStateOf("login") }
                var currentPatient by remember { mutableStateOf<Patient?>(null) }
                var patientsList by remember { mutableStateOf(PatientRepository.patients.toList()) }

                when (currentScreen) {
                    // 2. Agregamos la ruta del Login
                    "login" -> LoginScreen(
                        onNavigateToRecovery = { currentScreen = "recovery" },
                        onLoginClick = { currentScreen = "home" }
                    )

                    // 3. Agregamos la ruta de Recuperación
                    "recovery" -> PasswordRecoveryScreen(
                        onBackClick = { currentScreen = "login" }
                    )

                    // 4. El resto de tu flujo original se mantiene intacto
                    "home" -> HomeScreen(
                        onRegisterClick = { currentScreen = "register" },
                        onViewPatientsClick = { currentScreen = "patientsList" }
                    )
                    "register" -> RegisterScreen(
                        onBackClick = { currentScreen = "home" },
                        onCancelClick = { currentScreen = "home" },
                        onRegisterClick = { patient ->
                            PatientRepository.addPatient(patient)
                            patientsList = PatientRepository.patients.toList()
                            currentPatient = patient
                            currentScreen = "consent"
                        }
                    )
                    "consent" -> currentPatient?.let { patient ->
                        ConsentScreen(
                            patient = patient,
                            onBackClick = { currentScreen = "register" },
                            onConsentAccepted = { currentScreen = "evaluation" }
                        )
                    }
                    "patientsList" -> PatientsListScreen(
                        patients = patientsList,
                        onBackClick = { currentScreen = "home" },
                        onPatientClick = { patient ->
                            currentPatient = patient
                            currentScreen = "evaluation"
                        }
                    )
                    "evaluation" -> currentPatient?.let { patient ->
                        EvaluationScreen(
                            patient = patient,
                            onChangePatient = { currentScreen = "patientsList" },
                            onHomeClick = { currentScreen = "home" },
                            onComfortClick = { currentScreen = "comfortB" },
                            onRassClick = { currentScreen = "Rass" },
                            onDolorClick = { currentScreen = "Dolor"},
                            onHistorialClick = { currentScreen = "historial" },
                            onInfoClick = { currentScreen = "info" }
                        )
                    }
                    "comfortB" -> currentPatient?.let { patient ->
                        ComfortBScreen(
                            patient = patient,
                            onBackClick = { currentScreen = "evaluation" },
                            onNewEvaluation = { currentScreen = "evaluation" },
                            onHomeClick = { currentScreen = "home" }
                        )
                    }
                    "Rass" -> currentPatient?.let { patient ->
                        RassScreen(
                            patient = patient,
                            onBackClick = { currentScreen = "evaluation" },
                            onNewEvaluation = { currentScreen = "evaluation" },
                            onHomeClick = { currentScreen = "home" }
                        )
                    }
                    "Dolor" -> currentPatient?.let { patient ->
                        DolorScreen(
                            patient = patient,
                            onBackClick = {currentScreen = "evaluation"},
                            onNewEvaluation = { currentScreen = "evaluation" },
                            onHomeClick = { currentScreen = "home" }
                        )
                    }
                    "historial" -> HistorialScreen(
                        onBackClick = { currentScreen = "evaluation" }
                    )
                    "info" -> InfoScreen(
                        onBackClick = { currentScreen = "evaluation" }
                    )
                }
            }
        }
    }
}