import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime


@Entity @Table(name = "escalas_comfort_b")
data class EscalaComfortB(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne val paciente: Paciente,
    val alerta: Int,        // 1-5
    val calma: Int,         // 1-5
    val responsivaRespiratoria: Int, // 1-5
    val llanto: Int,        // 1-5
    val movimiento: Int,    // 1-5
    val tensionMuscular: Int, // 1-5
    val tensionFacial: Int, // 1-5
    val puntajeTotal: Int,
    val observaciones: String? = null,
    val registradoPor: String,
    val fecha: LocalDateTime = LocalDateTime.now()
)