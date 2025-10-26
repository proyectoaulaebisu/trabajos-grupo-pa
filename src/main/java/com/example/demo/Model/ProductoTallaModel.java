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

    @Column(name = "tallaCalzado", nullable = false)
    private int tallaCalzado;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    // Constructores
    public ProductoTallaModel() {}


        //Cuando se crea un objeto Ropa se le coloca su determinada talla y se le asigna valor 0 a la talla de calzado
    public ProductoTallaModel(ProductoModel producto, TallaEnum talla, Integer cantidad) {
        this.producto = producto;
        this.talla = talla;
        this.tallaCalzado = CalzadoTallaEnum.Na.getTalla();
        this.cantidad = cantidad;
    }

        //Cuando se crea un objeto Calzado se le coloca su determinada talla de calzado y se le asigna valor Na a la talla de ropa
    public ProductoTallaModel(ProductoModel producto, int tallaCalzado, Integer cantidad) {
        this.producto = producto;
        this.talla = TallaEnum.Na;
        this.tallaCalzado = tallaCalzado; 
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

    public int getTallaCalzado() {
        return tallaCalzado;
    }

    public void setTallaCalzado(int tallaCalzado) {
        this.tallaCalzado = tallaCalzado;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}