package barberclub.generationbackend.service;

import barberclub.generationbackend.entity.Cita;
import barberclub.generationbackend.repository.CitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CitaService {

    private final CitaRepository citaRepository;

    // Inyeccion de dependencias
    public CitaService(CitaRepository citaRepository) {
        this.citaRepository = citaRepository;
    }

    // Listar todas las citas
    public List<Cita> listarCitas() {
        return citaRepository.findAll();
    }

    // Buscar una cita por ID
    public Optional<Cita> buscarPorId(Integer id) {
        return citaRepository.findById(id);
    }

    // Consultar las citas de un usuario
    public List<Cita> listarPorUsuario(Integer idUsuario) {
        return citaRepository.findByIdUsuario(idUsuario);
    }

    // Crear una nueva cita
    @Transactional
    public Cita crearCita(Cita cita) {

        cita.setIdCita(null);
        cita.setFechaCreacion(null);

        return citaRepository.save(cita);
    }

    // Actualizar una cita existente
    @Transactional
    public Optional<Cita> actualizarCita(Integer id, Cita cita) {

        return citaRepository.findById(id).map(citaExistente -> {

            citaExistente.setIdUsuario(cita.getIdUsuario());
            citaExistente.setIdBarbero(cita.getIdBarbero());
            citaExistente.setFecha(cita.getFecha());
            citaExistente.setHora(cita.getHora());
            citaExistente.setTotal(cita.getTotal());
            citaExistente.setEstado(cita.getEstado());
            citaExistente.setMetodoPago(cita.getMetodoPago());

            return citaRepository.save(citaExistente);
        });
    }

    // Eliminar una cita
    @Transactional
    public boolean eliminarCita(Integer id) {

        if (!citaRepository.existsById(id)) {
            return false;
        }

        citaRepository.deleteById(id);
        return true;
    }
}