package com.senticare.util

import PacienteResponseDTO
import EscalaComfortB
import EscalaFlacc
import EscalaRass
import Paciente
import com.senticare.dto.ComfortBResponseDTO
import com.senticare.dto.FlaccResponseDTO
import com.senticare.dto.RassResponseDTO

/*import com.senticare.service.ComfortBService
import com.senticare.service.FlaccService
import com.senticare.service.RassService*/

fun Paciente.toResponseDTO() = PacienteResponseDTO(
    id             = id,
    nombre         = nombre,
    apellido       = apellido,
    edad           = edad,
    numeroHistoria = numeroHistoria,
    diagnostico    = diagnostico,
    estado         = estado.name,
    fechaIngreso   = fechaIngreso
)

fun EscalaFlacc.toResponseDTO() = FlaccResponseDTO(
    id = id,
    pacienteId = paciente.id,
    pacienteNombre = "${paciente.nombre} ${paciente.apellido}",
    cara = cara,
    piernas = piernas,
    actividad = actividad,
    llanto = llanto,
    consolabilidad = consolabilidad,
    puntajeTotal = puntajeTotal,
    interpretacion = FlaccService.interpretar(puntajeTotal),
    observaciones = observaciones,
    registradoPor = registradoPor,
    fecha = fecha
)

fun EscalaRass.toResponseDTO(): RassResponseDTO = RassResponseDTO(
    id = id,
    pacienteId = paciente.id,
    pacienteNombre = "${paciente.nombre} ${paciente.apellido}",
    puntuacion = puntuacion,
    descripcion = descripcion,
    nivelSedacion = RassService.nivelSedacion(puntuacion),
    observaciones = observaciones,
    registradoPor = registradoPor,
    fecha = fecha
)

fun EscalaComfortB.toResponseDTO(): ComfortBResponseDTO = ComfortBResponseDTO(
    id                     = id,
    pacienteId             = paciente.id,
    pacienteNombre         = "${paciente.nombre} ${paciente.apellido}",
    alerta                 = alerta,
    calma                  = calma,
    responsivaRespiratoria = responsivaRespiratoria,
    llanto                 = llanto,
    movimiento             = movimiento,
    tensionMuscular        = tensionMuscular,
    tensionFacial          = tensionFacial,
    puntajeTotal           = puntajeTotal,
    interpretacion         = ComfortBService.interpretar(puntajeTotal),
    observaciones          = observaciones,
    registradoPor          = registradoPor,
    fecha                  = fecha
)