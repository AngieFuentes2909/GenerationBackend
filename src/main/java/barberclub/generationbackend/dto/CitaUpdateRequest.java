package barberclub.generationbackend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO para actualizaciones parciales de una cita.
 * Todos los campos son opcionales: si llegan en null se conserva el valor actual.
 */
public record CitaUpdateRequest(
        Integer idUsuario,
        Integer idBarbero,
        LocalDate fecha,
        LocalTime hora,
        BigDecimal total,
        String estado,
        String metodoPago
) {
}
