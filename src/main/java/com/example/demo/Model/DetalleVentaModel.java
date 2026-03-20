package com.example.demo.Model;
import jakarta.persistence.*;

@Entity
@Table(name = "detalle_ventas",
    indexes = {
        @Index(name = "idx_venta_id", columnList = "venta_id"),
        @Index(name = "idx_producto_codigo", columnList = "producto_codigo")
    }
)
public class DetalleVentaModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long CompraId;

    @ManyToOne(fetch = FetchType.LAZY) // Lazy para evitar carga excesiva
    @JoinColumn(name = "venta_id") // Renombrado a venta_id para claridad
    private VentaModel venta;

    @ManyToOne(fetch = FetchType.LAZY) // Lazy para evitar N+1 queries
    @JoinColumn(name = "producto_codigo") // Renombrado a producto_codigo para claridad
    private ProductoModel producto;

    private Integer cantidad;
    private Double subtotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "talla", nullable = false)
    private TallaEnum talla;

    @Column(name = "talla_calzado", nullable = false) // Nuevo campo para talla de calzado
    private int tallaCalzado;
    
    public DetalleVentaModel(Long CompraId, VentaModel venta, ProductoModel producto, TallaEnum talla, int tallaCalzado, Integer cantidad, Double subtotal) {
        this.CompraId = CompraId;
        this.venta = venta;
        this.producto = producto;
        this.talla = talla;
        this.tallaCalzado = tallaCalzado;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
    }

    public DetalleVentaModel() {
        this.talla = TallaEnum.Na; // Valor por defecto
        this.tallaCalzado = CalzadoTallaEnum.Na.getTalla(); // Valor por defecto
    }

    public Long getCompraId() { // Renombré getId() a getCompraId() para consistencia
        return CompraId;
    }
    public void setCompraId(Long CompraId) {
        this.CompraId = CompraId;
    }
    public VentaModel getVenta() {
        return venta;
    }
    public void setVenta(VentaModel venta) {
        this.venta = venta;
    }
    public ProductoModel getProducto() {
        return producto;
    }
    public void setProducto(ProductoModel producto) {
        this.producto = producto;
    }
    public Integer getCantidad() {
        return cantidad;
    }
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
    public Double getSubtotal() {
        return subtotal;
    }
    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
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