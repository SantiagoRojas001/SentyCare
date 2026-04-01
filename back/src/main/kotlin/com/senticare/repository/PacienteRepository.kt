import org.springframework.data.jpa.repository.JpaRepository

interface PacienteRepository : JpaRepository<Paciente, Long> {
    fun findByEstado(estado: EstadoPaciente): List<Paciente>
    fun findByNumeroHistoria(numeroHistoria: String): Paciente?
    fun findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
        nombre: String,
        apellido: String
    ): List<Paciente>
}