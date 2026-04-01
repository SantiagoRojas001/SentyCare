
import EscalaRass
import PacienteRepository
import RassRepository
import com.senticare.dto.RassDTO
import com.senticare.dto.RassResponseDTO
import com.senticare.util.toResponseDTO
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class RassService(
    private val repo: RassRepository,
    private val pacienteRepo: PacienteRepository
) {

    fun registrar(dto: RassDTO, uid: String): RassResponseDTO {  // <-- RassResponseDTO
        val paciente = pacienteRepo.findById(dto.pacienteId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente ${dto.pacienteId} no encontrado") }

        val escala = EscalaRass(
            paciente      = paciente,
            puntuacion    = dto.puntuacion,
            descripcion   = describir(dto.puntuacion),
            observaciones = dto.observaciones,
            registradoPor = uid
        )
        return repo.save(escala).toResponseDTO()
    }

    fun historialPorPaciente(pacienteId: Long): List<RassResponseDTO> {  // <-- RassResponseDTO
        pacienteRepo.findById(pacienteId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente $pacienteId no encontrado") }
        return repo.findByPacienteIdOrderByFechaDesc(pacienteId)
            .map { it.toResponseDTO() }
    }

    fun obtenerPorId(id: Long): RassResponseDTO =  // <-- RassResponseDTO
        repo.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evaluación $id no encontrada") }
            .toResponseDTO()

    companion object {
        fun describir(puntuacion: Int) = when (puntuacion) {
            4    -> "Combativo"
            3    -> "Muy agitado"
            2    -> "Agitado"
            1    -> "Inquieto"
            0    -> "Alerta y calmado"
            -1   -> "Somnoliento"
            -2   -> "Sedación leve"
            -3   -> "Sedación moderada"
            -4   -> "Sedación profunda"
            -5   -> "No despertable"
            else -> "Puntuación inválida"
        }

        fun nivelSedacion(puntuacion: Int) = when {
            puntuacion > 0   -> "Agitación"
            puntuacion == 0  -> "Óptimo"
            puntuacion >= -2 -> "Sedación leve-moderada"
            else             -> "Sedación profunda"
        }
    }
}