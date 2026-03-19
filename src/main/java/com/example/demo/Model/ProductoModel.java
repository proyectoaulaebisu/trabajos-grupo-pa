package com.example.demo.Model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "productos")
public class ProductoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "precio", nullable = false)
    private Double precio;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductoTallaModel> tallasCantidades = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false)
    private CategoriaEnum categoria;
    
    @Column(name = "imagen_url")
    private String imagenUrl;

    @Column(name = "activo")
    private Boolean activo = true;

    public ProductoModel() {
    }

    public ProductoModel(Long codigo, String nombre, Double precio, CategoriaEnum categoria) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public Set<ProductoTallaModel> getTallasCantidades() {
        return tallasCantidades;
    }

    public void setTallasCantidades(Set<ProductoTallaModel> tallasCantidades) {
        this.tallasCantidades = tallasCantidades;
    }

    // Métodos helper para manejar las tallas y cantidades

        //Metodo para agregar ropa y cantidad
    public void agregarTallaCantidad(TallaEnum talla, Integer cantidad) {
        ProductoTallaModel productoTalla = new ProductoTallaModel(this, talla, cantidad);
        tallasCantidades.add(productoTalla);
    }

        //Metodo para agregar calzado y cantidad
    public void agregarTallaCalzado(Integer talla, Integer cantidad) {
        ProductoTallaModel productoCalzadoTalla = new ProductoTallaModel(this, talla, cantidad);
        tallasCantidades.add(productoCalzadoTalla);
    }

        //Metodo para remover ropa y cantidad
    public void removerTallaCantidad(TallaEnum talla) {
        tallasCantidades.removeIf(pt -> pt.getTalla().equals(talla));
    }

        //Metodo para remover calzado y cantidad
    public void removerTallaCalzado(Integer talla) {
        tallasCantidades.removeIf(pt -> pt.getTallaCalzado() == talla);
    }

        //Metodo para actualizar la cantidad de una determinada talla de ropa
    public void actualizarCantidad(TallaEnum talla, Integer nuevaCantidad) {
        tallasCantidades.stream()
            .filter(pt -> pt.getTalla().equals(talla))
            .findFirst()
            .ifPresent(pt -> pt.setCantidad(nuevaCantidad));
    }

        //Metodo para actualizar la cantidad de una determinada talla de calzado
    public void actualizarCantidadCalzado(Integer talla, Integer nuevaCantidad) {
        tallasCantidades.stream()
            .filter(pt -> pt.getTallaCalzado() == talla)
            .findFirst()
            .ifPresent(pt -> pt.setCantidad(nuevaCantidad));
    }

    public Integer getCantidadTotal() {
        return tallasCantidades.stream()
            .mapToInt(ProductoTallaModel::getCantidad)
            .sum();
    }
    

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
    
    public CategoriaEnum getCategoria() {
        return categoria;
    }
    public void setCategoria(CategoriaEnum categoria) {
        this.categoria = categoria;
    }

    public String getImagenUrl() {
        if (imagenUrl == null || imagenUrl.isEmpty()) {
            return "/img/imgDefecto.png";
        }
        // URL externa o ruta ya absoluta
        if (imagenUrl.startsWith("http") || imagenUrl.startsWith("/")) {
            return imagenUrl;
        }
        // Nombre de archivo UUID (subido via FileStorageService) → va a /uploads/
        if (imagenUrl.matches("[0-9a-fA-F\\-]{36}\\..+")) {
            return "/uploads/" + imagenUrl;
        }
        // Nombre simple → imagen estática en /img/ImgProductos/
        return "/img/ImgProductos/" + imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }


    
    
}

