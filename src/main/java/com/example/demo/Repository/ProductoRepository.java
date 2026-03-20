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
    
    // OPTIMIZACIÓN: Query antigua sin paginación (mantener para compatibilidad, pero deprecada)
    @Query("SELECT DISTINCT p FROM ProductoModel p LEFT JOIN FETCH p.tallasCantidades")
    @Deprecated
    List<ProductoModel> findAllWithTallas();
    
    // OPTIMIZACIÓN: Query antigua sin paginación (mantener para compatibilidad, pero deprecada)
    @Query("SELECT DISTINCT p FROM ProductoModel p LEFT JOIN FETCH p.tallasCantidades pt WHERE p.activo = true OR p.activo IS NULL")
    @Deprecated
    List<ProductoModel> findActivosWithTallas();
    
    // OPTIMIZACIÓN: Query nueva con paginación - LAZY loading de tallasCantidades (mejor rendimiento)
    @Query("SELECT p FROM ProductoModel p WHERE p.activo = true OR p.activo IS NULL")
    Page<ProductoModel> findActivosWithPagination(Pageable pageable);
    
    // OPTIMIZACIÓN: Query para obtener todos activos con paginación
    Page<ProductoModel> findByActivoTrueOrActivoIsNull(Pageable pageable);
    
    @Query("SELECT DISTINCT p FROM ProductoModel p LEFT JOIN FETCH p.tallasCantidades pt WHERE pt.cantidad < 5 OR (SELECT COUNT(pt2) FROM ProductoTallaModel pt2 WHERE pt2.producto = p AND pt2.cantidad < 5) > 0")
    Page<ProductoModel> findProductosConStockBajo(Pageable pageable);
}
