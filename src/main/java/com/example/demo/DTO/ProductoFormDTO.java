package com.example.demo.DTO;

import java.util.Map;

public class ProductoFormDTO {
    private Long codigo;
    private String nombre;
    private Double precio;
    private String categoria;
    private String imagenUrl;
    private Map<String, Integer> tallasCantidades;

    // Constructores
    public ProductoFormDTO() {}

    // Getters y Setters
    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public Map<String, Integer> getTallasCantidades() {
        return tallasCantidades;
    }

    public void setTallasCantidades(Map<String, Integer> tallasCantidades) {
        this.tallasCantidades = tallasCantidades;
    }
}