package com.example.demo.Model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "productos")
public class Producto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;
    
    @Column(name = "nombre")
    private String nombre;

    @Column(name = "precio")
    private Double precio;

    @Column(name = "categoria")
    private String categoria;
    @Column(name = "imagen_url")
    private String imagenUrl;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductoTalla> tallasCantidades = new HashSet<>();

    // Constructor
    public Producto() {}

    public Producto(String nombre, Double precio, String categoria) {
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    // Getters y Setters básicos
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

    public Set<ProductoTalla> getTallasCantidades() {
        return tallasCantidades;
    }

    public void setTallasCantidades(Set<ProductoTalla> tallasCantidades) {
        this.tallasCantidades = tallasCantidades;
    }

    // Métodos helper para manejar la relación
    public void agregarTallaCantidad(String talla, Integer cantidad) {
        ProductoTalla productoTalla = new ProductoTalla(this, talla, cantidad);
        tallasCantidades.add(productoTalla);
    }

    public void removerTallaCantidad(String talla) {
        tallasCantidades.removeIf(pt -> pt.getTalla().equals(talla));
    }

    public void actualizarCantidad(String talla, Integer nuevaCantidad) {
        tallasCantidades.stream()
            .filter(pt -> pt.getTalla().equals(talla))
            .findFirst()
            .ifPresent(pt -> pt.setCantidad(nuevaCantidad));
    }

    // Método para obtener la cantidad total de todas las tallas
    public Integer getCantidadTotal() {
        return tallasCantidades.stream()
            .mapToInt(ProductoTalla::getCantidad)
            .sum();
    }
}