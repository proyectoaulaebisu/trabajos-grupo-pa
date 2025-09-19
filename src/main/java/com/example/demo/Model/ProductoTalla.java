package com.example.demo.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "producto_talla")
public class ProductoTalla {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "producto_codigo", nullable = false)
    private Producto producto;

    @Column(name = "talla", nullable = false)
    private String talla;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    // Constructores
    public ProductoTalla() {}

    public ProductoTalla(Producto producto, String talla, Integer cantidad) {
        this.producto = producto;
        this.talla = talla;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}