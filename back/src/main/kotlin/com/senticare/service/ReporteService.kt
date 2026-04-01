package com.senticare.service

import ComfortBRepository
import FlaccRepository
import PacienteRepository
import RassRepository
import com.google.api.gax.rpc.NotFoundException
import com.senticare.dto.PuntoTendenciaDTO
import com.senticare.dto.ReportePacienteDTO
import com.senticare.dto.ResumenEscalasDTO
import com.senticare.dto.TendenciasDTO
import com.senticare.dto.UltimasEvaluacionesDTO
import com.senticare.util.toResponseDTO
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@Service
class ReporteService(
    private val pacienteRepo: PacienteRepository,
    private val flaccRepo: FlaccRepository,
    private val rassRepo: RassRepository,
    private val comfortBRepo: ComfortBRepository
) {

    fun generarReporteCompleto(pacienteId: Long): ReportePacienteDTO {
        val paciente = pacienteRepo.findById(pacienteId)
            .orElseThrow { ResponseStatusException (HttpStatus.NOT_FOUND,"Paciente $pacienteId no encontrado") }

        val flaccList  = flaccRepo.findByPacienteIdOrderByFechaDesc(pacienteId)
        val rassList   = rassRepo.findByPacienteIdOrderByFechaDesc(pacienteId)
        val comfortList = comfortBRepo.findByPacienteIdOrderByFechaDesc(pacienteId)

        return ReportePacienteDTO(
            paciente = paciente.toResponseDTO(),
            resumenEscalas = ResumenEscalasDTO(
                totalEvaluacionesFlacc = flaccList.size,
                totalEvaluacionesRass = rassList.size,
                totalEvaluacionesComfortB = comfortList.size,
                promedioFlacc = flaccList.takeIf { it.isNotEmpty() }?.map { it.puntajeTotal.toDouble() }?.average(),
                promedioRass = rassList.takeIf { it.isNotEmpty() }?.map { it.puntuacion.toDouble() }?.average(),
                promedioComfortB = comfortList.takeIf { it.isNotEmpty() }?.map { it.puntajeTotal.toDouble() }?.average()
            ),
            ultimasEvaluaciones = UltimasEvaluacionesDTO(
                flacc = flaccList.firstOrNull()?.toResponseDTO(),
                rass = rassList.firstOrNull()?.toResponseDTO() ,
                comfortB = comfortList.firstOrNull()?.toResponseDTO()
            ),
            tendencias = calcularTendencia(pacienteId, 7)
        )
    }

    fun obtenerUltimas(pacienteId: Long): UltimasEvaluacionesDTO {
        pacienteRepo.findById(pacienteId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND,"Paciente $pacienteId no encontrado") }
        return UltimasEvaluacionesDTO(
            flacc    = flaccRepo.findTopByPacienteIdOrderByFechaDesc(pacienteId)?.toResponseDTO(),
            rass     = rassRepo.findTopByPacienteIdOrderByFechaDesc(pacienteId)?.toResponseDTO(),
            comfortB = comfortBRepo.findTopByPacienteIdOrderByFechaDesc(pacienteId)?.toResponseDTO()
        )
    }

    fun calcularTendencia(pacienteId: Long, dias: Int): TendenciasDTO {
        val desde = LocalDateTime.now().minusDays(dias.toLong())

        val flaccTendencia = flaccRepo
            .findByPacienteIdAndFechaAfterOrderByFecha(pacienteId, desde)
            .groupBy { it.fecha.toLocalDate() }
            .map { (fecha, lista) ->
                PuntoTendenciaDTO(fecha, lista.map { it.puntajeTotal.toDouble() }.average())
            }

        val rassTendencia = rassRepo
            .findByPacienteIdAndFechaAfterOrderByFecha(pacienteId, desde)
            .groupBy { it.fecha.toLocalDate() }
            .map { (fecha, lista) ->
                PuntoTendenciaDTO(fecha, lista.map { it.puntuacion.toDouble() }.average())
            }

        val comfortTendencia = comfortBRepo
            .findByPacienteIdAndFechaAfterOrderByFecha(pacienteId, desde)
            .groupBy { it.fecha.toLocalDate() }
            .map { (fecha, lista) ->
                PuntoTendenciaDTO(fecha, lista.map { it.puntajeTotal.toDouble() }.average())
            }

        return TendenciasDTO(flaccTendencia, rassTendencia, comfortTendencia)
    }

    fun resumenDashboard(): List<ResumenPacienteDashboardDTO> {
        return pacienteRepo.findByEstado(EstadoPaciente.ACTIVO).map { paciente ->
            val ultimaFlacc    = flaccRepo.findTopByPacienteIdOrderByFechaDesc(paciente.id)
            val ultimaRass     = rassRepo.findTopByPacienteIdOrderByFechaDesc(paciente.id)
            val ultimaComfortB = comfortBRepo.findTopByPacienteIdOrderByFechaDesc(paciente.id)

            ResumenPacienteDashboardDTO(
                pacienteId      = paciente.id,
                nombreCompleto  = "${paciente.nombre} ${paciente.apellido}",
                numeroHistoria  = paciente.numeroHistoria,
                ultimoFlacc     = ultimaFlacc?.puntajeTotal,
                interpretacionFlacc = ultimaFlacc?.let { FlaccService.interpretar(it.puntajeTotal) },
                ultimoRass      = ultimaRass?.puntuacion,
                descripcionRass = ultimaRass?.let { RassService.describir(it.puntuacion) },
                ultimoComfortB  = ultimaComfortB?.puntajeTotal,
                interpretacionComfortB = ultimaComfortB?.let { ComfortBService.interpretar(it.puntajeTotal) },
                fechaUltimaEval = maxOfOrNull(
                    ultimaFlacc?.fecha,
                    ultimaRass?.fecha,
                    ultimaComfortB?.fecha
                )
            )
        }
    }

    // Helper para comparar fechas nullable
    private fun maxOfOrNull(vararg fechas: LocalDateTime?): LocalDateTime? =
        fechas.filterNotNull().maxOrNull()
}

// DTO adicional para el dashboard
data class ResumenPacienteDashboardDTO(
    val pacienteId: Long,
    val nombreCompleto: String,
    val numeroHistoria: String,
    val ultimoFlacc: Int?,
    val interpretacionFlacc: String?,
    val ultimoRass: Int?,
    val descripcionRass: String?,
    val ultimoComfortB: Int?,
    val interpretacionComfortB: String?,
    val fechaUltimaEval: LocalDateTime?
)