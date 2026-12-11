package com.example.integr_api.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.integr_api.model.Libro;
import com.example.integr_api.service.LibroService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    public ResponseEntity<List<Libro>> listarLibros() {
        return ResponseEntity.ok(libroService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Libro> buscarLibro(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.buscarPorId(id));
    }

    // Validación con @Valid: devuelve 400 Bad Request automático si falta título o autorId
    public record LibroRequest(
        @NotBlank(message = "El título es obligatorio") String titulo,
        String genero,
        Integer anioPublicacion,
        @NotNull(message = "El autorId es obligatorio") Long autorId
    ) {}

    @PostMapping
    public ResponseEntity<Libro> crearLibro(@Valid @RequestBody LibroRequest request) {
        Libro guardado = libroService.guardar(
            request.titulo(),
            request.genero(),
            request.anioPublicacion(),
            request.autorId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }
}
