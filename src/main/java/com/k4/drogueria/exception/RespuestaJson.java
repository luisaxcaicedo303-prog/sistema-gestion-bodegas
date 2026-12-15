package com.k4.drogueria.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

// escribe a mano el JSON de error cuando falla la seguridad
final class RespuestaJson {

    private RespuestaJson() {
    }

    static void escribir(HttpServletRequest request, HttpServletResponse response,
                         int estado, String error, String mensaje) throws IOException {
        String json = "{"
                + "\"fecha\":\"" + LocalDateTime.now() + "\","
                + "\"estado\":" + estado + ","
                + "\"error\":\"" + escapar(error) + "\","
                + "\"mensaje\":\"" + escapar(mensaje) + "\","
                + "\"ruta\":\"" + escapar(request.getRequestURI()) + "\","
                + "\"detalles\":[]"
                + "}";

        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}