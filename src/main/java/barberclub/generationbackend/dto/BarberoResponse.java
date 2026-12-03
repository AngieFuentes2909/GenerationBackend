package barberclub.generationbackend.dto;

import barberclub.generationbackend.entity.Barbero;

public record BarberoResponse(
        Integer idBarbero,
        String nombre,
        String especialidad,
        String fotoUrl,
        Boolean activo
) {

    public static BarberoResponse from(Barbero b) {
        return new BarberoResponse(
                b.getIdBarbero(),
                b.getNombre(),
                b.getEspecialidad(),
                b.getFotoUrl(),
                b.getActivo()
        );
    }
}