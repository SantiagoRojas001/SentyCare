import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

interface ComfortBRepository : JpaRepository<EscalaComfortB, Long> {
    fun findByPacienteIdOrderByFechaDesc(pacienteId: Long): List<EscalaComfortB>
    fun findTopByPacienteIdOrderByFechaDesc(pacienteId: Long): EscalaComfortB?
    fun findByPacienteIdAndFechaAfterOrderByFecha(
        pacienteId: Long,
        fecha: LocalDateTime
    ): List<EscalaComfortB>
}