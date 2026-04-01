package com.senticare.dto

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import java.time.LocalDateTime

data class FlaccDTO(
    @field:NotNull val pacienteId: Long,

    @field:Min(0) @field:Max(2)
    val cara: Int,          // 0=relajada, 1=muecas, 2=fruncido/mandíbula

    @field:Min(0) @field:Max(2)
    val piernas: Int,       // 0=normal, 1=inquieto, 2=pateando

    @field:Min(0) @field:Max(2)
    val actividad: Int,     // 0=quieto, 1=retorciéndose, 2=arqueado/rígido

    @field:Min(0) @field:Max(2)
    val llanto: Int,        // 0=sin llanto, 1=gemidos, 2=llanto continuo

    @field:Min(0) @field:Max(2)
    val consolabilidad: Int,// 0=contento, 1=tranquilizable, 2=inconsolable

    val observaciones: String? = null
)

data class FlaccResponseDTO(
    val id: Long,
    val pacienteId: Long,
    val pacienteNombre: String,
    val cara: Int,
    val piernas: Int,
    val actividad: Int,
    val llanto: Int,
    val consolabilidad: Int,
    val puntajeTotal: Int,
    val interpretacion: String,
    val observaciones: String?,
    val registradoPor: String,
    val fecha: LocalDateTime
)

// --- RASS ---
data class RassDTO(
    @field:NotNull val pacienteId: Long,

    @field:Min(-5) @field:Max(4)
    val puntuacion: Int,
    /*
     * +4 Combativo      +3 Muy agitado    +2 Agitado       +1 Inquieto
     *  0 Alerta/calmado -1 Somnoliento    -2 Sedación leve -3 Sedación moderada
     * -4 Sedación prof. -5 No despertable
     */
    val observaciones: String? = null
)

data class RassResponseDTO(
    val id: Long,
    val pacienteId: Long,
    val pacienteNombre: String,
    val puntuacion: Int,
    val descripcion: String,
    val nivelSedacion: String,
    val observaciones: String?,
    val registradoPor: String,
    val fecha: LocalDateTime
)

// --- COMFORT-B ---
data class ComfortBDTO(
    @field:NotNull val pacienteId: Long,

    @field:Min(1) @field:Max(5)
    val alerta: Int,                    // 1=profundamente dormido ... 5=muy alerta

    @field:Min(1) @field:Max(5)
    val calma: Int,                     // 1=tranquilo ... 5=muy ansioso

    @field:Min(1) @field:Max(5)
    val responsivaRespiratoria: Int,    // 1=sin respuesta ... 5=lucha con ventilador

    @field:Min(1) @field:Max(5)
    val llanto: Int,                    // 1=respiración tranquila ... 5=llora fuerte

    @field:Min(1) @field:Max(5)
    val movimiento: Int,                // 1=sin movimiento ... 5=movimiento constante

    @field:Min(1) @field:Max(5)
    val tensionMuscular: Int,           // 1=relajado ... 5=máxima tensión

    @field:Min(1) @field:Max(5)
    val tensionFacial: Int,             // 1=relajado ... 5=máxima tensión facial

    val observaciones: String? = null
)

data class ComfortBResponseDTO(
    val id: Long,
    val pacienteId: Long,
    val pacienteNombre: String,
    val alerta: Int,
    val calma: Int,
    val responsivaRespiratoria: Int,
    val llanto: Int,
    val movimiento: Int,
    val tensionMuscular: Int,
    val tensionFacial: Int,
    val puntajeTotal: Int,
    val interpretacion: String,
    val observaciones: String?,
    val registradoPor: String,
    val fecha: LocalDateTime
)