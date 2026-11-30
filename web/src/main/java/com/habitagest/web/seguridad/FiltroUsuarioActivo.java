package com.habitagest.web.seguridad;

import com.habitagest.web.usuarios.Usuario;
import com.habitagest.web.usuarios.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Cierra la sesión de un usuario que el administrador del sistema desactivó mientras la tenía abierta: en su
 * siguiente petición pierde la sesión y vuelve a la página de aterrizaje.
 */
public class FiltroUsuarioActivo extends OncePerRequestFilter {

    private final UsuarioRepository repositorio;

    public FiltroUsuarioActivo(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (repositorio != null && autenticacion != null && autenticacion.isAuthenticated()
                && !(autenticacion instanceof AnonymousAuthenticationToken)) {
            Optional<Usuario> usuario = repositorio.findByUsuario(autenticacion.getName());
            if (usuario != null && usuario.isPresent() && !usuario.get().isActivo()) {
                SecurityContextHolder.clearContext();
                HttpSession sesion = peticion.getSession(false);
                if (sesion != null) {
                    sesion.invalidate();
                }
                respuesta.sendRedirect(peticion.getContextPath() + "/?inactivo");
                return;
            }
        }
        cadena.doFilter(peticion, respuesta);
    }
}
