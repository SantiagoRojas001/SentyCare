package com.senticare.dto

//import ComfortBResponseDTO
//import FlaccResponseDTO
import PacienteResponseDTO
//import RassResponseDTO
import java.time.LocalDate

data class ReportePacienteDTO(
    val paciente: PacienteResponseDTO,
    val resumenEscalas: ResumenEscalasDTO,
    val ultimasEvaluaciones: UltimasEvaluacionesDTO,
    val tendencias: TendenciasDTO
)

data class ResumenEscalasDTO(
    val totalEvaluacionesFlacc: Int,
    val totalEvaluacionesRass: Int,
    val totalEvaluacionesComfortB: Int,
    val promedioFlacc: Double?,
    val promedioRass: Double?,
    val promedioComfortB: Double?
)

data class UltimasEvaluacionesDTO(
    val flacc: FlaccResponseDTO?,
    val rass: RassResponseDTO?,
    val comfortB: ComfortBResponseDTO?
)

data class TendenciasDTO(
    val flaccUltimos7Dias: List<PuntoTendenciaDTO>,
    val rassUltimos7Dias: List<PuntoTendenciaDTO>,
    val comfortBUltimos7Dias: List<PuntoTendenciaDTO>
)

data class PuntoTendenciaDTO(
    val fecha: LocalDate,
    val promedioDia: Double
)