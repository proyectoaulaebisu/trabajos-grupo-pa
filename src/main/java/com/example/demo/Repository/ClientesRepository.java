package com.example.demo.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.Model.ClientesModel;

@Repository
public interface ClientesRepository extends JpaRepository<ClientesModel, Long> {
    ClientesModel findByEmail(String email);

    ClientesModel findByDocumento(String documento);

    Page<ClientesModel> findByEmailContaining(String email, Pageable pageable);

    @Query("SELECT c FROM ClientesModel c WHERE c.id = :id OR c.email LIKE %:email%")
Page<ClientesModel> findByIdOrEmail(@Param("id") Long id, @Param("email") String email, Pageable pageable);
}