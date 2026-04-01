import com.senticare.dto.FlaccDTO
import org.springframework.stereotype.Service
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException


@Service
class FlaccService(private val repo: FlaccRepository, private val pacienteRepo: PacienteRepository) {
    fun registrar(dto: FlaccDTO, uid: String): EscalaFlacc {
        val paciente = pacienteRepo.findById(dto.pacienteId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND,"Paciente no encontrado") }
        val total = dto.cara + dto.piernas + dto.actividad + dto.llanto + dto.consolabilidad
        val escala = EscalaFlacc(
            paciente = paciente,
            cara = dto.cara, piernas = dto.piernas,
            actividad = dto.actividad, llanto = dto.llanto,
            consolabilidad = dto.consolabilidad,
            puntajeTotal = total,
            observaciones = dto.observaciones,
            registradoPor = uid
        )
        return repo.save(escala)
    }

    fun historialPorPaciente(pacienteId: Long): List<EscalaFlacc> =
        repo.findByPacienteIdOrderByFechaDesc(pacienteId)

    companion object {
        fun interpretar(total: Int) = when (total) {
            0        -> "Sin dolor"
            in 1..3  -> "Dolor leve"
            in 4..6  -> "Dolor moderado"
            in 7..10 -> "Dolor severo"
            else     -> "Fuera de rango"
        }
    }
}