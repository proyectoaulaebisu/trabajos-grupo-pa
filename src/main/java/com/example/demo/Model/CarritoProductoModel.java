package com.example.demo.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "carritoProducto",
    indexes = {
        @Index(name = "idx_producto_codigo", columnList = "producto_codigo"),
        @Index(name = "idx_carrito_id", columnList = "carrito_id")
    }
)
public class CarritoProductoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrito_id", nullable = false)
    private CarritoModel carrito;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_codigo", nullable = false)
    private ProductoModel producto;

    @Enumerated(EnumType.STRING)
    @Column(name = "talla", nullable = false)
    private TallaEnum talla;

    @Column(name = "tallaCalzado", nullable = false)
    private int tallaCalzado;

    @Column(name = "cantidad", nullable = false)
    private int cantidad;

    public CarritoProductoModel() {
    }

    

    public CarritoProductoModel(CarritoModel carrito, ProductoModel producto, TallaEnum talla, int cantidad) {
        this.carrito = carrito;
        this.producto = producto;
        this.talla = talla;
        this.tallaCalzado = CalzadoTallaEnum.Na.getTalla();
        this.cantidad = cantidad;
    }

    public CarritoProductoModel(CarritoModel carrito, ProductoModel producto, int tallaCalzado, int cantidad) {
        this.carrito = carrito;
        this.producto = producto;
        this.talla = TallaEnum.Na;
        this.tallaCalzado = tallaCalzado;
        this.cantidad = cantidad;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CarritoModel getCarrito() {
        return carrito;
    }

    public void setCarrito(CarritoModel carrito) {
        this.carrito = carrito;
    }

    public ProductoModel getProducto() {
        return producto;
    }

    public void setProducto(ProductoModel producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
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
}
