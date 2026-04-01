import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime


@Entity @Table(name = "escalas_flacc")
data class EscalaFlacc(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne val paciente: Paciente,
    val cara: Int,          // 0-2
    val piernas: Int,       // 0-2
    val actividad: Int,     // 0-2
    val llanto: Int,        // 0-2
    val consolabilidad: Int,// 0-2
    val puntajeTotal: Int,  // suma automática
    val observaciones: String? = null,
    val registradoPor: String,
    val fecha: LocalDateTime = LocalDateTime.now()
)