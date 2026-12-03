package barberclub.generationbackend.repository;

import barberclub.generationbackend.entity.Barbero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BarberoRepository extends JpaRepository<Barbero, Integer> {

    List<Barbero> findAllByOrderByIdBarberoAsc();

    List<Barbero> findByActivoTrueOrderByIdBarberoAsc();
}