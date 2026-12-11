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

import com.example.integr_api.model.Autor;
import com.example.integr_api.model.Libro;
import com.example.integr_api.service.AutorService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService autorService;

    public AutorController(AutorService autorService) {
        this.autorService = autorService;
    }

    @GetMapping
    public ResponseEntity<List<Autor>> listarAutores() {
        return ResponseEntity.ok(autorService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Autor> buscarAutor(@PathVariable Long id) {
        return ResponseEntity.ok(autorService.buscarPorId(id));
    }

    @GetMapping("/{id}/libros")
    public ResponseEntity<List<Libro>> listarLibrosDeAutor(@PathVariable Long id) {
        return ResponseEntity.ok(autorService.obtenerLibrosPorAutor(id));
    }

    public record AutorRequest(@NotBlank(message = "El nombre es obligatorio") String nombre, String nacionalidad) {}

    @PostMapping
    public ResponseEntity<Autor> crearAutor(@Valid @RequestBody AutorRequest request) {
        Autor nuevo = new Autor();
        nuevo.setNombre(request.nombre());
        nuevo.setNacionalidad(request.nacionalidad());
        return ResponseEntity.status(HttpStatus.CREATED).body(autorService.guardar(nuevo));
    }
}