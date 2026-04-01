import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "pacientes")
data class Paciente(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val nombre: String,
    val apellido: String,
    val edad: Int,
    val numeroHistoria: String,
    val diagnostico: String,
    @Enumerated(EnumType.STRING) val estado: EstadoPaciente = EstadoPaciente.ACTIVO,
    val creadoPor: String, // UID de Firebase
    val fechaIngreso: LocalDateTime = LocalDateTime.now()
)

enum class EstadoPaciente { ACTIVO, ALTA, FALLECIDO }