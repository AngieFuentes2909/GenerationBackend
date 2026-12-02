package barberclub.generationbackend.controllers;

import barberclub.generationbackend.dto.servicioDTO;
import barberclub.generationbackend.entity.servicios;
import barberclub.generationbackend.repository.serviciosRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/api/servicios")
public class serviciosController {
    private final serviciosRepository repository;
    public serviciosController(serviciosRepository repository){
        this.repository = repository;
    }

    @GetMapping
    public List<servicioDTO> listar() {
        List<servicios> entidades = repository.findAll();
        List<servicioDTO> respuesta = new ArrayList<>();

        for (servicios entidad : entidades) {
            respuesta.add(new servicioDTO(entidad));
        }

        return respuesta;
    }


}
