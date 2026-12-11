package com.example.integr_api.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.example.integr_api.exception.ResourceNotFoundException;
import com.example.integr_api.model.Autor;
import com.example.integr_api.model.Libro;
import com.example.integr_api.repository.AutorRepository;
import com.example.integr_api.repository.LibroRepository;

@Service
public class AutorService {

    private final AutorRepository autorRepo;
    private final LibroRepository libroRepo;

    public AutorService(AutorRepository autorRepo, LibroRepository libroRepo) {
        this.autorRepo = autorRepo;
        this.libroRepo = libroRepo;
    }

    public List<Autor> listarTodos() {
        return autorRepo.findAll();
    }

    public Autor buscarPorId(Long id) {
        return autorRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Autor no encontrado con id: " + id));
    }

    public List<Libro> obtenerLibrosPorAutor(Long autorId) {
        if (!autorRepo.existsById(autorId)) {
            throw new ResourceNotFoundException("Autor no encontrado con id: " + autorId);
        }
        return libroRepo.findByAutorId(autorId);
    }

    public Autor guardar(Autor autor) {
        return autorRepo.save(autor);
    }
}