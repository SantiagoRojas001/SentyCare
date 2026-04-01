import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime


@Entity @Table(name = "escalas_rass")
data class EscalaRass(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne val paciente: Paciente,
    val puntuacion: Int,    // -5 a +4
    val descripcion: String,
    val observaciones: String? = null,
    val registradoPor: String,
    val fecha: LocalDateTime = LocalDateTime.now()
)