package com.example.auxiliar;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class ServicioAuxiliarApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServicioAuxiliarApplication.class, args);
    }

    // Endpoint de multas por atraso (sin base de datos)
    // Recibe seccion (o genero) y dias de atraso, regresando multaPorDia y multaTotal
    @GetMapping("/multa")
    public Map<String, Object> calcularMulta(
            @RequestParam(required = false) String seccion,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) Integer anio,
            @RequestParam(defaultValue = "1") int dias) {

        String categoria = (seccion != null && !seccion.isBlank()) ? seccion : (genero != null ? genero : "General");
        String normalizada = categoria.trim().toLowerCase();

        double multaPorDia;
        if (normalizada.contains("infantil")) {
            multaPorDia = 3.0;
        } else if (normalizada.contains("referencia") || normalizada.contains("ciencia")) {
            multaPorDia = 15.0;
        } else if (normalizada.contains("realismo") || normalizada.contains("novela")) {
            multaPorDia = 10.0;
        } else {
            multaPorDia = 5.0; // Sección General
        }

        // Recargo adicional si el libro es antiguo (anterior al año 2000)
        if (anio != null && anio < 2000) {
            multaPorDia += 5.0;
        }

        int diasValidos = Math.max(dias, 0);
        double multaTotal = multaPorDia * diasValidos;

        return Map.of(
            "seccion", categoria,
            "dias", diasValidos,
            "multaPorDia", multaPorDia,
            "multaTotal", multaTotal
        );
    }
}