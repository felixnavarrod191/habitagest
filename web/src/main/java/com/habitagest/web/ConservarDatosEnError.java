package com.habitagest.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Cuando un formulario (POST) termina en error, la pantalla se vuelve a mostrar con lo que la persona escribió para
 * que lo corrija sin teclearlo todo otra vez. Si la acción sale bien no se guarda nada y el formulario queda limpio.
 * Las contraseñas nunca se devuelven. Los datos viajan como atributos flash (una sola vez) con la ruta del formulario,
 * para que solo ese formulario los recupere.
 */
@Configuration
public class ConservarDatosEnError implements WebMvcConfigurer {

    /** Atributo con los valores escritos y atributo con la ruta del formulario al que pertenecen. */
    public static final String VALORES = "valores";
    public static final String VALORES_ACCION = "valoresAccion";

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(new Recordador());
    }

    static boolean esSecreto(String nombre) {
        String minuscula = nombre.toLowerCase();
        return minuscula.startsWith("_") || minuscula.contains("contrasena") || minuscula.contains("contraseña")
                || minuscula.contains("password") || minuscula.contains("clave");
    }

    static final class Recordador implements HandlerInterceptor {
        @Override
        public void postHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object manejador,
                ModelAndView vista) {
            if (!"POST".equalsIgnoreCase(peticion.getMethod())) {
                return;
            }
            Map<String, ?> flash = RequestContextUtils.getOutputFlashMap(peticion);
            if (!flash.containsKey("error")) {
                return;
            }
            Map<String, String> valores = new LinkedHashMap<>();
            peticion.getParameterMap().forEach((nombre, lista) -> {
                if (!esSecreto(nombre) && lista.length > 0) {
                    valores.put(nombre, lista[0]);
                }
            });
            RequestContextUtils.getOutputFlashMap(peticion).put(VALORES, valores);
            RequestContextUtils.getOutputFlashMap(peticion).put(VALORES_ACCION, peticion.getRequestURI());
        }
    }
}
