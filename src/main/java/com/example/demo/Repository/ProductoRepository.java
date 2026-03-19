package com.example.demo.Repository;

import com.example.demo.Model.ProductoModel;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<ProductoModel, Long> {
    List<ProductoModel> findByNombre(String nombre);
    
    @Query("SELECT DISTINCT p FROM ProductoModel p LEFT JOIN FETCH p.tallasCantidades")
    List<ProductoModel> findAllWithTallas();
    
    @Query("SELECT DISTINCT p FROM ProductoModel p LEFT JOIN FETCH p.tallasCantidades pt WHERE p.activo = true OR p.activo IS NULL")
    List<ProductoModel> findActivosWithTallas();
    
    @Query("SELECT DISTINCT p FROM ProductoModel p LEFT JOIN FETCH p.tallasCantidades pt WHERE pt.cantidad < 5 OR (SELECT COUNT(pt2) FROM ProductoTallaModel pt2 WHERE pt2.producto = p AND pt2.cantidad < 5) > 0")
    Page<ProductoModel> findProductosConStockBajo(Pageable pageable);
}
