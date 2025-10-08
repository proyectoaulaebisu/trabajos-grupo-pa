package com.example.demo.Repository;

import com.example.demo.Model.ProductoTalla;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoTallaRepository extends JpaRepository<ProductoTalla, Long> {
    List<ProductoTalla> findByProductoCodigo(Long productoCodigo);
    void deleteByProductoCodigo(Long productoCodigo);
}