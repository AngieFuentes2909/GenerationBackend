package barberclub.generationbackend.service;

import barberclub.generationbackend.dto.CitaUpdateRequest;
import barberclub.generationbackend.entity.Cita;
import barberclub.generationbackend.repository.BarberoRepository;
import barberclub.generationbackend.entity.Barbero;
import barberclub.generationbackend.repository.CitaRepository;
import barberclub.generationbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.Set;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha, la hora y el total son obligatorios."
            );
        }

        // Validar que la cita sea futura
        validarFechaHora(cita.getFecha(), cita.getHora());
        // Validar el total de la cita
        validarTotal(cita.getTotal());

        validarEstado(cita.getEstado());
        validarMetodoPago(cita.getMetodoPago());

        // Validar disponibilidad del barbero
        if (!"CANCELADA".equals(cita.getEstado())) {
            validarDisponibilidad(
                    cita.getIdBarbero(),
                    cita.getFecha(),
                    cita.getHora(),
                    null
            );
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

            // Validar la fecha y hora si se reprograma la cita
            if (datos.fecha() != null || datos.hora() != null) {

                validarFechaHora(
                        citaExistente.getFecha(),
                        citaExistente.getHora()
                );
            }
            // Validar disponibilidad al actualizar la cita
            if (!"CANCELADA".equals(citaExistente.getEstado())) {

                validarDisponibilidad(
                        citaExistente.getIdBarbero(),
                        citaExistente.getFecha(),
                        citaExistente.getHora(),
                        citaExistente.getIdCita()
                );
            }
            // Validar el total si se modifica
            if (datos.total() != null) {
                validarTotal(citaExistente.getTotal());
            }
            // Validar el estado si se modifica
            if (datos.estado() != null) {
                validarEstado(citaExistente.getEstado());
            }

              // Validar el metodo de pago si se modifica
            if (datos.metodoPago() != null) {
                validarMetodoPago(citaExistente.getMetodoPago());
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

    private void validarDisponibilidad(
            Integer idBarbero,
            LocalDate fecha,
            LocalTime hora,
            Integer idCita) {

        boolean ocupado;

        if (idCita == null) {

            ocupado = citaRepository
                    .existsByIdBarberoAndFechaAndHoraAndEstadoNot(
                            idBarbero, fecha, hora, "CANCELADA");

        } else {

            ocupado = citaRepository
                    .existsByIdBarberoAndFechaAndHoraAndEstadoNotAndIdCitaNot(
                            idBarbero, fecha, hora, "CANCELADA", idCita);
        }

        if (ocupado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El barbero ya tiene una cita en ese horario."
            );
        }
    }
    private void validarEstado(String estado) {

        Set<String> estadosPermitidos = Set.of(
                "PENDIENTE",
                "CONFIRMADA",
                "COMPLETADA",
                "CANCELADA"
        );

        if (estado == null || !estadosPermitidos.contains(estado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado de la cita no es valido."
            );
        }
    }
    private void validarMetodoPago(String metodoPago) {

        Set<String> metodosPermitidos = Set.of(
                "EFECTIVO",
                "NEQUI",
                "TARJETA",
                "TRANSFERENCIA"
        );

        if (metodoPago == null || !metodosPermitidos.contains(metodoPago)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El metodo de pago no es valido."
            );
        }
    }
    private void validarTotal(BigDecimal total) {

        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El total de la cita debe ser mayor a cero."
            );
        }
    }

    private void validarFechaHora(LocalDate fecha, LocalTime hora) {

        LocalDateTime fechaHoraCita = LocalDateTime.of(fecha, hora);

        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Bogota"));

        if (!fechaHoraCita.isAfter(ahora)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha y hora de la cita deben ser futuras."
            );
        }
    }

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

        Barbero barbero = barberoRepository.findById(idBarbero)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No existe un barbero con id " + idBarbero + "."
                ));

        if (!Boolean.TRUE.equals(barbero.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El barbero seleccionado no se encuentra activo."
            );
        }
    }
}


