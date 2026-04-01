import com.google.api.Authentication
import com.senticare.util.uid
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/pacientes")
class PacienteController(private val pacienteService: PacienteService) {

    @PostMapping
    fun registrar(
        @Valid @RequestBody dto: PacienteDTO,
        auth: Authentication
    ): ResponseEntity<PacienteResponseDTO> {
        val paciente = pacienteService.registrar(dto, auth.uid() )
        return ResponseEntity.status(HttpStatus.CREATED).body(paciente)
    }

    @GetMapping
    fun listar(
        @RequestParam(required = false) soloActivos: Boolean = true
    ): ResponseEntity<List<PacienteResponseDTO>> {
        val lista = if (soloActivos) pacienteService.listarActivos()
        else pacienteService.listarTodos()
        return ResponseEntity.ok(lista)
    }

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): ResponseEntity<PacienteResponseDTO> =
        ResponseEntity.ok(pacienteService.obtenerPorId(id))

    @PutMapping("/{id}")
    fun actualizar(
        @PathVariable id: Long,
        @Valid @RequestBody dto: PacienteDTO
    ): ResponseEntity<PacienteResponseDTO> =
        ResponseEntity.ok(pacienteService.actualizar(id, dto))

    @PatchMapping("/{id}/estado")
    fun cambiarEstado(
        @PathVariable id: Long,
        @RequestParam estado: EstadoPaciente
    ): ResponseEntity<PacienteResponseDTO> =
        ResponseEntity.ok(pacienteService.cambiarEstado(id, estado))

    @GetMapping("/buscar")
    fun buscar(
        @RequestParam termino: String
    ): ResponseEntity<List<PacienteResponseDTO>> =
        ResponseEntity.ok(pacienteService.buscar(termino))
}