package barberclub.generationbackend.service;

import barberclub.generationbackend.entity.DetalleCita;
import barberclub.generationbackend.repository.DetalleCitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DetalleCitaService {

    private final DetalleCitaRepository detalleCitaRepository;

    public DetalleCitaService(DetalleCitaRepository detalleCitaRepository) {
        this.detalleCitaRepository = detalleCitaRepository;
    }

    public List<DetalleCita> listarTodos() {
        return detalleCitaRepository.findAll();
    }

    public Optional<DetalleCita> buscarPorId(Long id) {
        return detalleCitaRepository.findById(id);
    }

    public List<DetalleCita> buscarPorCita(Long idCita) {
        return detalleCitaRepository.findByIdCita(idCita);
    }

    @Transactional
    public DetalleCita guardar(DetalleCita detalleCita) {
        return detalleCitaRepository.save(detalleCita);
    }

    // Actualizar solo los campos enviados
    @Transactional
    public Optional<DetalleCita> actualizar(Long id, DetalleCita detalleActualizado) {
        return detalleCitaRepository.findById(id).map(existente -> {
            if (detalleActualizado.getIdCita() != null) {
                existente.setIdCita(detalleActualizado.getIdCita());
            }
            if (detalleActualizado.getIdServicio() != null) {
                existente.setIdServicio(detalleActualizado.getIdServicio());
            }
            if (detalleActualizado.getPrecioUnitario() != null) {
                existente.setPrecioUnitario(detalleActualizado.getPrecioUnitario());
            }
            return detalleCitaRepository.save(existente);
        });
    }

    @Transactional
    public boolean eliminar(Long id) {
        if (!detalleCitaRepository.existsById(id)) {
            return false;
        }
        detalleCitaRepository.deleteById(id);
        return true;
    }
}