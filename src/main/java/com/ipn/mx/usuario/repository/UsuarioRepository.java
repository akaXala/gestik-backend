package com.ipn.mx.usuario.repository;

import com.ipn.mx.usuario.domain.Usuario;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // El rol se trae en la misma consulta: el DTO lleva su nombre
    @EntityGraph(attributePaths = "rol")
    List<Usuario> findByActivoUsuarioTrue(Sort sort);
}
