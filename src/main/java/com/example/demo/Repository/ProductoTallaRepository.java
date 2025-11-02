package com.example.demo.Repository;

import com.example.demo.Model.ProductoTallaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoTallaRepository extends JpaRepository<ProductoTallaModel, Long> {
    List<ProductoTallaModel> findByProductoCodigo(Long productoCodigo);
    void deleteByProductoCodigo(Long productoCodigo);
}