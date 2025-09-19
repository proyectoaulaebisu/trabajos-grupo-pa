package com.example.demo.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "producto_talla")
public class ProductoTallaModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "producto_codigo", nullable = false)
    private ProductoModel producto;

    @Enumerated(EnumType.STRING)
    @Column(name = "talla", nullable = false)
    private TallaEnum talla;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    // Constructores
    public ProductoTallaModel() {}

    public ProductoTallaModel(ProductoModel producto, TallaEnum talla, Integer cantidad) {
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

    public ProductoModel getProducto() {
        return producto;
    }

    public void setProducto(ProductoModel producto) {
        this.producto = producto;
    }

    public TallaEnum getTalla() {
        return talla;
    }

    public void setTalla(TallaEnum talla) {
        this.talla = talla;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}