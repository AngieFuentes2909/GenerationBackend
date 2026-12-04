package barberclub.generationbackend.service;

import barberclub.generationbackend.dto.ServicioRequest;
import barberclub.generationbackend.dto.servicioDTO;
import barberclub.generationbackend.entity.servicios;
import barberclub.generationbackend.repository.DetalleCitaRepository;
import barberclub.generationbackend.repository.serviciosRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ServicioService {

    private final serviciosRepository repository;
    private final DetalleCitaRepository detalleCitaRepository;

    public ServicioService(serviciosRepository repository,
                           DetalleCitaRepository detalleCitaRepository) {
        this.repository = repository;
        this.detalleCitaRepository = detalleCitaRepository;
    }

    @Transactional(readOnly = true)
    public List<servicioDTO> listar() {
        return repository.findAll().stream()
                .map(servicioDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public servicioDTO obtener(Integer id) {
        return new servicioDTO(buscar(id));
    }

    @Transactional
    public servicioDTO crear(ServicioRequest request) {
        servicios servicio = new servicios();
        aplicarDatos(servicio, request);
        return new servicioDTO(repository.save(servicio));
    }

    @Transactional
    public servicioDTO actualizar(Integer id, ServicioRequest request) {
        servicios servicio = buscar(id);
        aplicarDatos(servicio, request);
        return new servicioDTO(repository.save(servicio));
    }

    @Transactional
    public void eliminar(Integer id) {
        servicios servicio = buscar(id);

        // Evita el error de FK con un mensaje claro antes de intentar borrar
        if (detalleCitaRepository.existsByIdServicio(id.longValue())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar: el servicio está asociado a una o más citas.");
        }

        repository.delete(servicio);
        repository.flush();
    }

    /* ---------- privados ---------- */

    private servicios buscar(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe un servicio con id " + id + "."));
    }

    private void aplicarDatos(servicios servicio, ServicioRequest request) {
        servicio.setNombre(request.nombre().trim());
        servicio.setTipo(request.tipo().trim());
        servicio.setDuracion_minutos(request.duracion());
        servicio.setPrecio(request.precio());
        servicio.setImagen(vacioANulo(request.imagen()));
        servicio.setSede(request.sede().trim());
    }

    private String vacioANulo(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}
