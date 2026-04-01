import com.senticare.util.toResponseDTO
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class PacienteService(private val repo: PacienteRepository) {

    fun registrar(dto: PacienteDTO, uid: String): PacienteResponseDTO {
        repo.findByNumeroHistoria(dto.numeroHistoria)?.let {
            throw IllegalArgumentException("Ya existe un paciente con historia clínica ${dto.numeroHistoria}")
        }
        val paciente = Paciente(
            nombre          = dto.nombre,
            apellido        = dto.apellido,
            edad            = dto.edad,
            numeroHistoria  = dto.numeroHistoria,
            diagnostico     = dto.diagnostico,
            creadoPor       = uid
        )
        return repo.save(paciente).toResponseDTO()
    }

    fun listarActivos(): List<PacienteResponseDTO> =
        repo.findByEstado(EstadoPaciente.ACTIVO).map { it.toResponseDTO() }

    fun listarTodos(): List<PacienteResponseDTO> =
        repo.findAll().map { it.toResponseDTO() }

    fun obtenerPorId(id: Long): PacienteResponseDTO =
        repo.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND,"Paciente $id no encontrado") }
            .toResponseDTO()

    fun actualizar(id: Long, dto: PacienteDTO): PacienteResponseDTO {
        val paciente = repo.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Paciente $id no encontrado") }

        // Verificar que el número de historia no pertenezca a otro paciente
        repo.findByNumeroHistoria(dto.numeroHistoria)?.let {
            if (it.id != id) throw IllegalArgumentException(
                "El número de historia ${dto.numeroHistoria} ya está en uso"
            )
        }

        val actualizado = paciente.copy(
            nombre         = dto.nombre,
            apellido       = dto.apellido,
            edad           = dto.edad,
            numeroHistoria = dto.numeroHistoria,
            diagnostico    = dto.diagnostico
        )
        return repo.save(actualizado).toResponseDTO()
    }

    fun cambiarEstado(id: Long, estado: EstadoPaciente): PacienteResponseDTO {
        val paciente = repo.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND,"Paciente $id no encontrado") }
        return repo.save(paciente.copy(estado = estado)).toResponseDTO()
    }

    fun buscar(termino: String): List<PacienteResponseDTO> =
        repo.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(termino, termino)
            .map { it.toResponseDTO() }
}