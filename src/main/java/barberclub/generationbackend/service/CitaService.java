package barberclub.generationbackend.service;

import barberclub.generationbackend.dto.CitaUpdateRequest;
import barberclub.generationbackend.entity.Cita;
import barberclub.generationbackend.repository.BarberoRepository;
import barberclub.generationbackend.repository.CitaRepository;
import barberclub.generationbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;
    private final BarberoRepository barberoRepository;

    // Inyeccion de dependencias
    public CitaService(CitaRepository citaRepository,
                       UsuarioRepository usuarioRepository,
                       BarberoRepository barberoRepository) {
        this.citaRepository = citaRepository;
        this.usuarioRepository = usuarioRepository;
        this.barberoRepository = barberoRepository;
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

        validarReferencias(cita.getIdUsuario(), cita.getIdBarbero());

        if (cita.getFecha() == null || cita.getHora() == null || cita.getTotal() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha, la hora y el total son obligatorios.");
        }

        cita.setIdCita(null);
        cita.setFechaCreacion(null);

        return citaRepository.save(cita);
    }

    // Actualizar una cita existente (solo los campos enviados)
    @Transactional
    public Optional<Cita> actualizarCita(Integer id, CitaUpdateRequest datos) {

        return citaRepository.findById(id).map(citaExistente -> {

            if (datos.idUsuario() != null) {
                validarUsuario(datos.idUsuario());
                citaExistente.setIdUsuario(datos.idUsuario());
            }
            if (datos.idBarbero() != null) {
                validarBarbero(datos.idBarbero());
                citaExistente.setIdBarbero(datos.idBarbero());
            }
            if (datos.fecha() != null) {
                citaExistente.setFecha(datos.fecha());
            }
            if (datos.hora() != null) {
                citaExistente.setHora(datos.hora());
            }
            if (datos.total() != null) {
                citaExistente.setTotal(datos.total());
            }
            if (datos.estado() != null) {
                citaExistente.setEstado(datos.estado());
            }
            if (datos.metodoPago() != null) {
                citaExistente.setMetodoPago(datos.metodoPago());
            }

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

    /* ---------- validaciones ---------- */

    private void validarReferencias(Integer idUsuario, Integer idBarbero) {
        if (idUsuario == null || idBarbero == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El usuario y el barbero son obligatorios.");
        }
        validarUsuario(idUsuario);
        validarBarbero(idBarbero);
    }

    private void validarUsuario(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario.longValue())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No existe un usuario con id " + idUsuario + ".");
        }
    }

    private void validarBarbero(Integer idBarbero) {
        if (!barberoRepository.existsById(idBarbero)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No existe un barbero con id " + idBarbero + ".");
        }
    }
}
