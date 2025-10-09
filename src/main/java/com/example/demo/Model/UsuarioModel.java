package com.example.demo.Model;

import java.sql.Date;

import jakarta.persistence.*;


@Entity
@Table(name = "usuarios", uniqueConstraints = {@UniqueConstraint(columnNames = "email")})

public class UsuarioModel {
    @Id
    @Column(name = "id", nullable = false)
    private long Id;
    @Column(name = "nombre", nullable = false)
    private String nombre;
    @Column(name = "fecha_nac", nullable = false)
    private Date fecha_nac;
    @Column(name = "telefono", nullable = false)
    private String telefono;
    @Column(name = "email", nullable = false)
    private String email;
    @Column(name = "contrasena_enc", nullable = false)
    private String contrasena_enc;
    // Campo solo para recibir la contraseña del formulario (no se guarda en la BD)
    @Transient
    private String contrasena;

    @Column(name = "usrTipo", nullable = false)
    private String usrTipo;
    

    public UsuarioModel() {
    }

    public UsuarioModel(int Id, String nombre, Date fecha_nac, String telefono, String email, String contrasena_enc, String contrasena, String usrTipo) {
        this.Id = Id;
        this.nombre = nombre;
        this.fecha_nac = fecha_nac;
        this.telefono = telefono;
        this.email = email;
        this.contrasena_enc = contrasena_enc;
        this.contrasena = contrasena;
        this.usrTipo = usrTipo;
        
    }

    public long getId() {
        return Id;
    }

    public void setId(long Id) {
        this.Id = Id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFecha_nac() {
        return fecha_nac;
    }

    public void setFecha_nac(Date fecha_nac) {
        this.fecha_nac = fecha_nac;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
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

    public String getUsrTipo() {
        return usrTipo;
    }

    public void setUsrTipo(String usrTipo) {
        this.usrTipo = usrTipo;
    }

}