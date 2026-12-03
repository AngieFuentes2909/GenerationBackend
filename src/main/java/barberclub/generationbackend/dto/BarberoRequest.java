package barberclub.generationbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BarberoRequest(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
        String nombre,

        @NotBlank(message = "La especialidad es obligatoria.")
        @Size(min = 3, max = 150, message = "La especialidad debe tener entre 3 y 150 caracteres.")
        String especialidad,

        @Size(max = 1500000, message = "La imagen es demasiado pesada.")
        String fotoUrl,

        Boolean activo
) {
}