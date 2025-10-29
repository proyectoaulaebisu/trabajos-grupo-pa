package com.example.demo.DTO;

import java.util.List;


import com.example.demo.Model.ProductoModel;
import com.example.demo.Model.TallaEnum;

public class ProductoDto {
    private ProductoModel producto;
    private List<TallaEnum> tallasDisponibles;
    private List<Integer> calzadoTallasDisponibles;

    public ProductoDto(ProductoModel producto, List<TallaEnum> tallasDisponibles, List<Integer> calzadoTallasDisponibles) {
        this.producto = producto;
        this.tallasDisponibles = tallasDisponibles;
        this.calzadoTallasDisponibles = calzadoTallasDisponibles;
    }

    public ProductoModel getProducto() {
        return producto;
    }

    public List<TallaEnum> getTallasDisponibles() {
        return tallasDisponibles;
    }

    public List<Integer> getCalzadoTallasDisponibles() {
        return calzadoTallasDisponibles;
    }
}
