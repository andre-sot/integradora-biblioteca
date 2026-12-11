package com.example.integr_api.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.example.integr_api.exception.ResourceNotFoundException;
import com.example.integr_api.model.Autor;
import com.example.integr_api.model.Libro;
import com.example.integr_api.repository.AutorRepository;
import com.example.integr_api.repository.LibroRepository;

@Service
public class LibroService {

    private final LibroRepository libroRepo;
    private final AutorRepository autorRepo;
    private final RestTemplate restTemplate;

    @Value("${AUX_URL}")
    private String auxUrl;

    public LibroService(LibroRepository libroRepo, AutorRepository autorRepo, RestTemplate restTemplate) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
        this.restTemplate = restTemplate;
    }

    public List<Libro> listarTodos() {
        List<Libro> libros = libroRepo.findAll();
        libros.forEach(this::calcularMultaAuxiliar);
        return libros;
    }

    public Libro buscarPorId(Long id) {
        Libro libro = libroRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con id: " + id));
        calcularMultaAuxiliar(libro);
        return libro;
    }

    public Libro guardar(String titulo, String genero, Integer anioPublicacion, Long autorId) {
        Autor autor = autorRepo.findById(autorId)
            .orElseThrow(() -> new ResourceNotFoundException("No existe el autor con id: " + autorId));

        Libro libro = new Libro();
        libro.setTitulo(titulo);
        libro.setGenero(genero);
        libro.setAnioPublicacion(anioPublicacion);
        libro.setAutor(autor);

        Libro guardado = libroRepo.save(libro);
        calcularMultaAuxiliar(guardado);
        return guardado;
    }

    private void calcularMultaAuxiliar(Libro libro) {
        try {
            String url = auxUrl + "/api/multa?genero=" + libro.getGenero()
                       + "&anio=" + libro.getAnioPublicacion();
            Map<?, ?> respuesta = restTemplate.getForObject(url, Map.class);

            if (respuesta != null && respuesta.get("multaPorDia") != null) {
                libro.setMultaPorDia(Double.valueOf(respuesta.get("multaPorDia").toString()));
            }
        } catch (Exception e) {
            // Si el auxiliar no responde, multaPorDia queda en null y la API sigue funcionando
        }
    }
}