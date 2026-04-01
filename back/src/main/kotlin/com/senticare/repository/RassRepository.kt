import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

interface RassRepository : JpaRepository<EscalaRass, Long> {
    fun findByPacienteIdOrderByFechaDesc(pacienteId: Long): List<EscalaRass>
    fun findTopByPacienteIdOrderByFechaDesc(pacienteId: Long): EscalaRass?
    fun findByPacienteIdAndFechaAfterOrderByFecha(
        pacienteId: Long,
        fecha: LocalDateTime
    ): List<EscalaRass>
}