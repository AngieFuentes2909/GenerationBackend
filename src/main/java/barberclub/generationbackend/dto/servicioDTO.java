package barberclub.generationbackend.dto;

import barberclub.generationbackend.entity.servicios;

import java.math.BigDecimal;

public class servicioDTO {

    private final Integer id;
    private final String nombre;
    private final String tipo;
    private final String sede;
    private final Integer duracion;
    private final BigDecimal precio;
    private final String imagen;

    public servicioDTO(servicios servicio) {
        this.id = servicio.getId_servicio();
        this.nombre = servicio.getNombre();
        this.tipo = servicio.getTipo();
        this.sede = servicio.getSede();
        this.duracion = servicio.getDuracion_minutos();
        this.precio = servicio.getPrecio();
        this.imagen = servicio.getImagen();
    }

    public Integer getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getTipo() {
        return tipo;
    }
    public String getSede() {
        return sede;
    }
    public Integer getDuracion() {
        return duracion;
    }
    public BigDecimal getPrecio() {
        return precio;
    }
    public String getImagen() {
        return imagen;
    }
}