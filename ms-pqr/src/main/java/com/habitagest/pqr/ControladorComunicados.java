package com.habitagest.pqr;

import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de comunicados de contracts/pqr.yaml (REQ-PH-031 y REQ-PH-032). */
@RestController
public class ControladorComunicados {

    private final ServicioComunicados servicio;

    public ControladorComunicados(ServicioComunicados servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/comunicados")
    @ResponseStatus(HttpStatus.CREATED)
    public Comunicado publicar(@Valid @RequestBody ComunicadoNuevo cuerpo,
            @RequestHeader(value = "X-Usuario", defaultValue = "sistema") String usuario) {
        return servicio.publicar(cuerpo.titulo(), cuerpo.texto(), cuerpo.vigenteHasta(), usuario);
    }

    @PostMapping("/comunicados/{id}/edicion")
    public Comunicado editar(@PathVariable String id, @Valid @RequestBody ComunicadoNuevo cuerpo) {
        return servicio.editar(id, cuerpo.titulo(), cuerpo.texto(), cuerpo.vigenteHasta());
    }

    @PostMapping("/comunicados/{id}/eliminacion")
    public void eliminar(@PathVariable String id) {
        servicio.eliminar(id);
    }

    @GetMapping("/comunicados")
    public List<Comunicado> vigentes() {
        return servicio.vigentes();
    }
}
