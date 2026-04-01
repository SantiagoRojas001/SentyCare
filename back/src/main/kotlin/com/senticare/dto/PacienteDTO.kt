import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import java.time.LocalDateTime

data class PacienteDTO(
    @field:NotBlank(message = "El nombre es obligatorio")
    val nombre: String,

    @field:NotBlank(message = "El apellido es obligatorio")
    val apellido: String,

    @field:Min(0) @field:Max(120)
    val edad: Int,

    @field:NotBlank(message = "El número de historia es obligatorio")
    val numeroHistoria: String,

    @field:NotBlank(message = "El diagnóstico es obligatorio")
    val diagnostico: String
)

data class PacienteResponseDTO(
    val id: Long,
    val nombre: String,
    val apellido: String,
    val edad: Int,
    val numeroHistoria: String,
    val diagnostico: String,
    val estado: String,
    val fechaIngreso: LocalDateTime
)