import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

interface FlaccRepository : JpaRepository<EscalaFlacc, Long> {
    fun findByPacienteIdOrderByFechaDesc(pacienteId: Long): List<EscalaFlacc>
    fun findTopByPacienteIdOrderByFechaDesc(pacienteId: Long): EscalaFlacc?
    fun findByPacienteIdAndFechaAfterOrderByFecha(
        pacienteId: Long,
        fecha: LocalDateTime
    ): List<EscalaFlacc>
}