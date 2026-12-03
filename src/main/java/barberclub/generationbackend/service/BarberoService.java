package barberclub.generationbackend.service;

import barberclub.generationbackend.dto.BarberoRequest;
import barberclub.generationbackend.dto.BarberoResponse;
import barberclub.generationbackend.entity.Barbero;
import barberclub.generationbackend.repository.BarberoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BarberoService {

    private final BarberoRepository repository;

    public BarberoService(BarberoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BarberoResponse> listar(Boolean soloActivos) {
        List<Barbero> lista = Boolean.TRUE.equals(soloActivos)
                ? repository.findByActivoTrueOrderByIdBarberoAsc()
                : repository.findAllByOrderByIdBarberoAsc();
        return lista.stream().map(BarberoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BarberoResponse obtener(Integer id) {
        return BarberoResponse.from(buscar(id));
    }

    @Transactional
    public BarberoResponse crear(BarberoRequest request) {
        Barbero barbero = new Barbero();
        aplicarDatos(barbero, request);
        barbero.setActivo(request.activo() == null ? Boolean.TRUE : request.activo());
        return BarberoResponse.from(repository.save(barbero));
    }

    @Transactional
    public BarberoResponse actualizar(Integer id, BarberoRequest request) {
        Barbero barbero = buscar(id);
        aplicarDatos(barbero, request);
        if (request.activo() != null) {
            barbero.setActivo(request.activo());
        }
        return BarberoResponse.from(repository.save(barbero));
    }

    @Transactional
    public void eliminar(Integer id) {
        Barbero barbero = buscar(id);
        repository.delete(barbero);
        // flush: si el barbero tiene citas (fk_cita_barbero), el error salta aquí
        repository.flush();
    }

    /* ---------- privados ---------- */

    private Barbero buscar(Integer id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un barbero con id " + id + "."));
    }

    private void aplicarDatos(Barbero barbero, BarberoRequest request) {
        barbero.setNombre(request.nombre().trim());
        barbero.setEspecialidad(request.especialidad().trim());
        barbero.setFotoUrl(vacioANulo(request.fotoUrl()));
    }

    private String vacioANulo(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}