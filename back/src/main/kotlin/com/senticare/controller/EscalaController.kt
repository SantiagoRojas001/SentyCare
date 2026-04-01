import com.google.api.Authentication
import com.senticare.dto.ComfortBDTO
import com.senticare.dto.ComfortBResponseDTO
import com.senticare.dto.FlaccDTO
import com.senticare.dto.RassDTO
import com.senticare.dto.RassResponseDTO
import com.senticare.util.uid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/escalas")
class EscalaController(
    private val flaccService: FlaccService,
    private val rassService: RassService,
    private val comfortBService: ComfortBService
) {
    // --- FLACC ---
    @PostMapping("/flacc")
    fun registrarFlacc(@RequestBody dto: FlaccDTO, auth: Authentication): ResponseEntity<EscalaFlacc> {
        val escala = flaccService.registrar(dto, auth.uid ())
        return ResponseEntity.status(HttpStatus.CREATED).body(escala)
    }

    @GetMapping("/flacc/paciente/{pacienteId}")
    fun historialFlacc(@PathVariable pacienteId: Long): List<EscalaFlacc> =
        flaccService.historialPorPaciente(pacienteId)

    // --- RASS ---
    @PostMapping("/rass")
    fun registrarRass(@RequestBody dto: RassDTO, auth: Authentication): ResponseEntity<RassResponseDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(rassService.registrar(dto, auth.uid()))

    @GetMapping("/rass/paciente/{pacienteId}")
    fun historialRass(@PathVariable pacienteId: Long): List<RassResponseDTO> =
        rassService.historialPorPaciente(pacienteId)

    // --- COMFORT-B ---
    @PostMapping("/comfort-b")
    fun registrarComfortB(@RequestBody dto: ComfortBDTO, auth: Authentication): ResponseEntity<ComfortBResponseDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(comfortBService.registrar(dto, auth.uid()))

    @GetMapping("/comfort-b/paciente/{pacienteId}")
    fun historialComfortB(@PathVariable pacienteId: Long): List<ComfortBResponseDTO> =
        comfortBService.historialPorPaciente(pacienteId)
}