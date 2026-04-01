import com.senticare.dto.ComfortBDTO
import com.senticare.dto.ComfortBResponseDTO
import com.senticare.util.toResponseDTO
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException


@Service
class ComfortBService(
    private val repo: ComfortBRepository,
    private val pacienteRepo: PacienteRepository
) {

    fun registrar(dto: ComfortBDTO, uid: String): ComfortBResponseDTO {
        val paciente = pacienteRepo.findById(dto.pacienteId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND,"Paciente ${dto.pacienteId} no encontrado") }

        val total = dto.alerta + dto.calma + dto.responsivaRespiratoria +
                dto.llanto + dto.movimiento + dto.tensionMuscular + dto.tensionFacial

        val escala = EscalaComfortB(
            paciente               = paciente,
            alerta                 = dto.alerta,
            calma                  = dto.calma,
            responsivaRespiratoria = dto.responsivaRespiratoria,
            llanto                 = dto.llanto,
            movimiento             = dto.movimiento,
            tensionMuscular        = dto.tensionMuscular,
            tensionFacial          = dto.tensionFacial,
            puntajeTotal           = total,
            observaciones          = dto.observaciones,
            registradoPor          = uid
        )
        return repo.save(escala).toResponseDTO()
    }

    fun historialPorPaciente(pacienteId: Long): List<ComfortBResponseDTO> {
        pacienteRepo.findById(pacienteId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND,"Paciente $pacienteId no encontrado") }
        return repo.findByPacienteIdOrderByFechaDesc(pacienteId)
            .map { it.toResponseDTO() }
    }

    fun obtenerPorId(id: Long): ComfortBResponseDTO =
        repo.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND,"Evaluación COMFORT-B $id no encontrada") }
            .toResponseDTO()

    companion object {
        fun interpretar(total: Int) = when (total) {
            in 7..13  -> "Sedación adecuada / sin dolor"
            in 14..22 -> "Sedación moderada / dolor leve-moderado"
            in 23..35 -> "Sedación insuficiente / dolor severo"
            else      -> "Fuera de rango"
        }
    }
}