package barberclub.generationbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos de entrada para crear o actualizar un servicio.
 * Los nombres coinciden con los que devuelve servicioDTO.
 */
public record ServicioRequest(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
        String nombre,

        @NotBlank(message = "El tipo es obligatorio.")
        @Size(min = 3, max = 50, message = "El tipo debe tener entre 3 y 50 caracteres.")
        String tipo,

        @NotNull(message = "La duración es obligatoria.")
        @Positive(message = "La duración debe ser mayor que cero.")
        Integer duracion,

        @NotNull(message = "El precio es obligatorio.")
        @Positive(message = "El precio debe ser mayor que cero.")
        BigDecimal precio,

        @Size(max = 1500000, message = "La imagen es demasiado pesada.")
        String imagen,

        @NotBlank(message = "La sede es obligatoria.")
        @Size(max = 100, message = "La sede no puede superar los 100 caracteres.")
        String sede
) {
}
