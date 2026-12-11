package com.example.integr_api.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.integr_api.model.Libro;

public interface LibroRepository extends JpaRepository<Libro,Long>{

    List<Libro> findByAutorId(Long autorId);
}
