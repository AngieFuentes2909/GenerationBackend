package barberclub.generationbackend.repository;

import barberclub.generationbackend.entity.DetalleCita;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleCitaRepository extends JpaRepository<DetalleCita, Long> {

    List<DetalleCita> findByIdCita(Long idCita);

    boolean existsByIdServicio(Long idServicio);
}