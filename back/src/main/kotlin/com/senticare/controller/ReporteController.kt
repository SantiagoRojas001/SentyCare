import com.senticare.dto.ReportePacienteDTO
import com.senticare.dto.TendenciasDTO
import com.senticare.dto.UltimasEvaluacionesDTO
import com.senticare.service.ReporteService
import com.senticare.service.ResumenPacienteDashboardDTO
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/reportes")
class ReporteController(private val reporteService: ReporteService) {

    // Reporte consolidado completo de un paciente
    @GetMapping("/paciente/{pacienteId}")
    fun reporteCompleto(
        @PathVariable pacienteId: Long
    ): ResponseEntity<ReportePacienteDTO> {
        val reporte = reporteService.generarReporteCompleto(pacienteId)
        return ResponseEntity.ok(reporte)
    }

    // Solo las últimas evaluaciones de las 3 escalas
    @GetMapping("/paciente/{pacienteId}/ultimas")
    fun ultimasEvaluaciones(
        @PathVariable pacienteId: Long
    ): ResponseEntity<UltimasEvaluacionesDTO> {
        val ultimas = reporteService.obtenerUltimas(pacienteId)
        return ResponseEntity.ok(ultimas)
    }

    // Tendencia de los últimos N días (para el dashboard con gráficas)
    @GetMapping("/paciente/{pacienteId}/tendencia")
    fun tendencia(
        @PathVariable pacienteId: Long,
        @RequestParam(defaultValue = "7") dias: Int
    ): ResponseEntity<TendenciasDTO> {
        val tendencia = reporteService.calcularTendencia(pacienteId, dias)
        return ResponseEntity.ok(tendencia)
    }

    // Resumen general de todos los pacientes activos (para el dashboard principal)
    @GetMapping("/dashboard")
    fun dashboard(): ResponseEntity<List<ResumenPacienteDashboardDTO>> {
        val resumen = reporteService.resumenDashboard()
        return ResponseEntity.ok(resumen)
    }
}