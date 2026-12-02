package com.stomas.guardias.model;

public class Usuario {

    private String id;
    private String nombre;
    private String rut;
    private String correo;
    private String rol; // "GUARDIA" o "SUPERVISOR"
    private String instalacionId;

    // Constructor vacio requerido por Firebase Firestore
    public Usuario() {
    }

    public Usuario(String id, String nombre, String rut, String correo, String rol, String instalacionId) {
        this.id = id;
        this.nombre = nombre;
        this.rut = rut;
        this.correo = correo;
        this.rol = rol;
        this.instalacionId = instalacionId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getInstalacionId() { return instalacionId; }
    public void setInstalacionId(String instalacionId) { this.instalacionId = instalacionId; }
}