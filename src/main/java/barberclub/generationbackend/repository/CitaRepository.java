package barberclub.generationbackend.repository;

import barberclub.generationbackend.entity.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer> {

    // Consultar las citas de un usuario
    List<Cita> findByIdUsuario(Integer idUsuario);

}