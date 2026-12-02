package barberclub.generationbackend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;


@Entity
@Table(name = "servicios")
public class servicios {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_servicio;
    private String nombre;
    private String tipo;
    private Integer duracion_minutos;
    @Column(precision = 10, scale = 2)
    private BigDecimal precio;
    @Column(columnDefinition = "text")
    private String imagen;
    private String sede;


    public servicios(){

    }

    public Integer getId_servicio(){
        return id_servicio;
    }

    public String getSede(){
        return sede;
    }

    public String getNombre(){
        return nombre;
    }

    public String getTipo(){
        return tipo;
    }

    public Integer getDuracion_minutos(){
        return duracion_minutos;
    }

    public BigDecimal getPrecio(){
        return precio;
    }

    public String getImagen(){
        return imagen;
    }

    public void setId_servicio(Integer idServicio){
        this.id_servicio = idServicio;
    }

    public void setSede(String sede){
        this.sede = sede;
    }

    public void setNombre(String nombre){
        this.nombre = nombre;
    }

    public void setTipo(String tipo){
        this.tipo = tipo;
    }

    public void setDuracion_minutos(Integer duracionMinutos){
        this.duracion_minutos = duracionMinutos;
    }

    public void setPrecio(BigDecimal precio){
        this.precio = precio;
    }

    public void setImagen(String imagen){
        this.imagen = imagen;
    }

}