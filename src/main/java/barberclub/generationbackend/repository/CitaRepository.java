package barberclub.generationbackend.repository;

import barberclub.generationbackend.entity.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer> {

    // Consultar las citas de un usuario
    List<Cita> findByIdUsuario(Integer idUsuario);

    // Verificar si el barbero tiene una cita en ese horario
    boolean existsByIdBarberoAndFechaAndHoraAndEstadoNot(
            Integer idBarbero,
            LocalDate fecha,
            LocalTime hora,
            String estado
    );

    // Verificar disponibilidad al actualizar una cita
    boolean existsByIdBarberoAndFechaAndHoraAndEstadoNotAndIdCitaNot(
            Integer idBarbero,
            LocalDate fecha,
            LocalTime hora,
            String estado,
            Integer idCita
    );
}