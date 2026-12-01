package com.habitagest.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.habitagest.web.api.ClienteApi;
import com.habitagest.web.api.ErrorDelServicio;
import com.habitagest.web.areas.ControladorAdministracion;
import com.habitagest.web.seguridad.SeguridadConfig;
import com.habitagest.web.usuarios.ControladorUsuarios;
import com.habitagest.web.usuarios.UsuarioRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** Si un formulario termina en error se conservan los datos escritos (menos la contraseña); si sale bien, queda limpio. */
@WebMvcTest(controllers = {ControladorAdministracion.class, ControladorUsuarios.class})
@Import({SeguridadConfig.class, ConservarDatosEnError.class})
class ConservarDatosEnErrorTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UsuarioRepository usuarios;

    @MockBean
    private ClienteApi api;

    private static int veces(String texto, String buscado) {
        int cuenta = 0;
        for (int i = texto.indexOf(buscado); i >= 0; i = texto.indexOf(buscado, i + 1)) {
            cuenta++;
        }
        return cuenta;
    }

    @Test
    void conErrorElFormularioGuardaLoEscrito() throws Exception {
        when(api.post(eq("/copropiedad/torres"), anyMap())).thenThrow(new ErrorDelServicio(409, "La torre ya existe."));

        mvc.perform(post("/administracion/copropiedad/torres").with(user("admin").roles("ADMIN_CONJUNTO")).with(csrf())
                .param("nombre", "Torre Z"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "La torre ya existe."))
                .andExpect(flash().attribute("valores", Map.of("nombre", "Torre Z")))
                .andExpect(flash().attribute("valoresAccion", "/administracion/copropiedad/torres"));
    }

    @Test
    void conExitoNoSeGuardaNada() throws Exception {
        mvc.perform(post("/administracion/copropiedad/torres").with(user("admin").roles("ADMIN_CONJUNTO")).with(csrf())
                .param("nombre", "Torre Z"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("mensaje"))
                .andExpect(flash().attributeCount(1));
    }

    @Test
    void laPantallaRepintaSoloElFormularioQueFallo() throws Exception {
        String pagina = mvc.perform(get("/administracion/copropiedad").with(user("admin").roles("ADMIN_CONJUNTO"))
                .flashAttr("error", "La torre ya existe.")
                .flashAttr("valores", Map.of("nombre", "Torre Z"))
                .flashAttr("valoresAccion", "/administracion/copropiedad/torres"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertEquals(1, veces(pagina, "value=\"Torre Z\""));
    }

    @Test
    void sinErrorLaPantallaSaleVacia() throws Exception {
        mvc.perform(get("/administracion/copropiedad").with(user("admin").roles("ADMIN_CONJUNTO")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Torre Z"))));
    }

    @Test
    void alCrearUnUsuarioConErrorSeGuardaTodoMenosLaContrasena() throws Exception {
        mvc.perform(post("/sistema/usuarios").with(user("admin").roles("ADMIN_SISTEMA")).with(csrf())
                .param("usuario", "marta").param("contrasena", "corta").param("rol", "CONTADOR")
                .param("nombreCompleto", "Marta Gómez").param("documento", "1002003004"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"))
                .andExpect(flash().attribute("valores", Map.of("usuario", "marta", "rol", "CONTADOR",
                        "nombreCompleto", "Marta Gómez", "documento", "1002003004")))
                .andExpect(flash().attribute("valoresAccion", "/sistema/usuarios"));
    }

    @Test
    void laPantallaDeUsuariosVuelveConLosDatosYElRolElegido() throws Exception {
        String pagina = mvc.perform(get("/sistema/usuarios").with(user("admin").roles("ADMIN_SISTEMA"))
                .flashAttr("error", "La contraseña debe tener al menos 8 caracteres.")
                .flashAttr("valores", Map.of("usuario", "marta", "rol", "CONTADOR",
                        "nombreCompleto", "Marta Gómez", "documento", "1002003004"))
                .flashAttr("valoresAccion", "/sistema/usuarios"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertEquals(1, veces(pagina, "value=\"marta\""));
        assertEquals(1, veces(pagina, "value=\"Marta Gómez\""));
        assertEquals(1, veces(pagina, "value=\"1002003004\""));
        assertEquals(1, veces(pagina, "selected=\"selected\""));
    }
}
