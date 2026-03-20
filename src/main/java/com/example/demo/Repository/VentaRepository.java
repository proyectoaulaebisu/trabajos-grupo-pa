// src/main/java/com/example/demo/Repository/VentaRepository.java
package com.example.demo.Repository;

import com.example.demo.Model.VentaModel;
import com.example.demo.Model.EstadoVentaEnum;
import com.example.demo.Model.ClientesModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<VentaModel, Long> {
    // Método para encontrar ventas por cliente
    List<VentaModel> findByCliente(ClientesModel cliente);

    // Método para encontrar ventas por fecha de creación (ej. para "ventas de hoy")
    List<VentaModel> findByFechaCreacionBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);
    
    // OPTIMIZACIÓN: Contar ventas por estado usando query en BD
    @Query("SELECT COUNT(v) FROM VentaModel v WHERE v.estado = :estado")
    long countByEstado(EstadoVentaEnum estado);
    
    // OPTIMIZACIÓN: Contar ventas hoy en BD
    @Query("SELECT COUNT(v) FROM VentaModel v WHERE CAST(v.fechaCreacion AS DATE) = CURRENT_DATE")
    long countVentasHoy();
    
    // OPTIMIZACIÓN: Sumar total de ventas en BD
    @Query("SELECT COALESCE(SUM(v.total), 0) FROM VentaModel v")
    double sumAllVentas();
}