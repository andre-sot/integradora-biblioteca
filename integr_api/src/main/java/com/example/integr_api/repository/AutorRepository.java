package com.example.integr_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.integr_api.model.Autor;

public interface AutorRepository extends JpaRepository <Autor, Long> { 

}
