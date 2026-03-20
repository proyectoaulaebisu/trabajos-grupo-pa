package com.example.demo.Model;

import java.sql.Date;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes", 
    uniqueConstraints = {@UniqueConstraint(columnNames = "email")},
    indexes = {@Index(name = "idx_email", columnList = "email")}
)
public class ClientesModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "documento", nullable = true)
    private String documento;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "fecha_nac")
    private Date fecha_nac;

    @Column(name = "direccion")
    private String direccion;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "contrasena_enc", nullable = false)
    private String contrasena_enc;

    // Campo solo para recibir la contraseña del formulario (no se guarda en la BD)
    @Transient
    private String contrasena;

    @Column(name = "rol", nullable = false)
    private String rol;

    @Column(name = "saldo")
    private double saldo;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "carrito_id", referencedColumnName = "id")
    private CarritoModel carrito;

    public ClientesModel() {
    }

    public ClientesModel(long id, String nombre, String telefono, Date fecha_nac, String direccion,
                        String email, String contrasena_enc, String contrasena, String rol, double saldo) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.fecha_nac = fecha_nac;
        this.direccion = direccion;
        this.email = email;
        this.contrasena_enc = contrasena_enc;
        this.contrasena = contrasena;
        this.rol = rol;
        this.saldo = saldo;
    }

    // ==================== GETTERS Y SETTERS ====================

    public Long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Date getFecha_nac() {
        return fecha_nac;
    }

    public void setFecha_nac(Date fecha_nac) {
        this.fecha_nac = fecha_nac;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena_enc() {
        return contrasena_enc;
    }

    public void setContrasena_enc(String contrasena_enc) {
        this.contrasena_enc = contrasena_enc;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }


    public CarritoModel getCarrito() {
        return carrito;
    }

    public void setCarrito(CarritoModel carrito) {
        this.carrito = carrito;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }   
}