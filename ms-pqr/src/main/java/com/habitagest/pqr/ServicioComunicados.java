package com.habitagest.pqr;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/** REQ-PH-031 y REQ-PH-032: publicar comunicados y mostrar solo los vigentes, del más reciente al más antiguo. */
@Service
public class ServicioComunicados {

    private final RepositorioComunicados comunicados;
    private final Clock reloj;

    public ServicioComunicados(RepositorioComunicados comunicados, Clock reloj) {
        this.comunicados = comunicados;
        this.reloj = reloj;
    }

    public Comunicado publicar(String titulo, String texto, LocalDate vigenteHasta) {
        return publicar(titulo, texto, vigenteHasta, null);
    }

    /** Publica el comunicado y guarda quién lo publicó y cuándo. */
    public Comunicado publicar(String titulo, String texto, LocalDate vigenteHasta, String autor) {
        validar(titulo, texto, vigenteHasta);
        Comunicado nuevo = new Comunicado(titulo.trim(), texto.trim(), vigenteHasta, LocalDateTime.now(reloj));
        nuevo.setPublicadoPor(autor == null || autor.isBlank() ? "sistema" : autor.trim());
        return comunicados.save(nuevo);
    }

    /** Corrige el título, el texto o la vigencia de un comunicado ya publicado. */
    public Comunicado editar(String id, String titulo, String texto, LocalDate vigenteHasta) {
        validar(titulo, texto, vigenteHasta);
        Comunicado comunicado = buscar(id);
        comunicado.setTitulo(titulo.trim());
        comunicado.setTexto(texto.trim());
        comunicado.setVigenteHasta(vigenteHasta);
        return comunicados.save(comunicado);
    }

    /** Elimina un comunicado (por ejemplo, uno publicado por error). */
    public void eliminar(String id) {
        comunicados.delete(buscar(id));
    }

    private Comunicado buscar(String id) {
        return comunicados.findById(id)
                .orElseThrow(() -> ErrorDeNegocio.noEncontrado("No existe el comunicado " + id + "."));
    }

    private void validar(String titulo, String texto, LocalDate vigenteHasta) {
        if (titulo == null || titulo.isBlank() || texto == null || texto.isBlank() || vigenteHasta == null) {
            throw ErrorDeNegocio.solicitudInvalida("El título, el texto y la vigencia son obligatorios.");
        }
        if (vigenteHasta.isBefore(LocalDate.now(reloj))) {
            throw ErrorDeNegocio.solicitudInvalida("La vigencia no puede ser anterior a hoy.");
        }
    }

    /** Un comunicado vigente se muestra hasta el final de su fecha de vigencia; después ya no aparece. */
    public List<Comunicado> vigentes() {
        LocalDate hoy = LocalDate.now(reloj);
        return comunicados.findAll().stream()
                .filter(comunicado -> !comunicado.getVigenteHasta().isBefore(hoy))
                .sorted(Comparator.comparing(Comunicado::getPublicado).reversed())
                .toList();
    }
}
