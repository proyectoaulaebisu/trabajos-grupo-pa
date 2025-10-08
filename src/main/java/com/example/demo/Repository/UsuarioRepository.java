package com.example.demo.Repository;

import com.example.demo.Model.UsuarioModel;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {
    UsuarioModel findByEmail(String email);
    
    Page<UsuarioModel> findByEmailContaining(String email, Pageable pageable);
    
    @Query("SELECT u FROM UsuarioModel u WHERE u.id = :id OR u.email LIKE %:email%")
    Page<UsuarioModel> findByIdOrEmail(@Param("id") Long id, @Param("email") String email, Pageable pageable);
}

