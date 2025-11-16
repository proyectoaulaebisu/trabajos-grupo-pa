package com.example.demo.Service;

public class ItemTemporal {
    private String nombreProducto;
    private String categoria;
    private String talla;
    private Integer tallaCalzado;
    private int cantidad;
    private float precio;

    public ItemTemporal(String nombreProducto, String categoria, String talla,
                        Integer tallaCalzado, int cantidad, float precio) {
        this.nombreProducto = nombreProducto;
        this.categoria = categoria;
        this.talla = talla;
        this.tallaCalzado = tallaCalzado;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public String getNombreProducto() { return nombreProducto; }
    public String getCategoria() { return categoria; }
    public String getTalla() { return talla; }
    public Integer getTallaCalzado() { return tallaCalzado; }
    public int getCantidad() { return cantidad; }
    public float getPrecio() { return precio; }
}
