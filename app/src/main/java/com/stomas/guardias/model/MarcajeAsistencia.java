package com.stomas.guardias.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.firebase.firestore.Exclude;

// Entity representa una tabla en la base de datos
@Entity(tableName = "marcajes_asistencia")
public class MarcajeAsistencia {

    @PrimaryKey
    @NonNull
    private String id; // generado en el dispositivo para evitar colisiones

    private String usuarioId;
    private String nombreGuardia;
    private String instalacionId;
    private String tipo;
    private String codigoPuntoQr; // Null si es ENTRADA o SALIDA
    private long timestamp;
    private double latitud;
    private double longitud;

    // Exclude evita subir este campo de control a Firestore
    @Exclude
    private boolean sincronizado;

    // Constructor vacio obligatorio para Room y Firebase Firestore
    public MarcajeAsistencia() {
        this.id = "";
    }

    @Ignore
    public MarcajeAsistencia(@NonNull String id, String usuarioId, String nombreGuardia,
                             String instalacionId, String tipo, String codigoPuntoQr,
                             long timestamp, double latitud, double longitud, boolean sincronizado) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.nombreGuardia = nombreGuardia;
        this.instalacionId = instalacionId;
        this.tipo = tipo;
        this.codigoPuntoQr = codigoPuntoQr;
        this.timestamp = timestamp;
        this.latitud = latitud;
        this.longitud = longitud;
        this.sincronizado = sincronizado;
    }

    // Getters y Setters
    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getNombreGuardia() { return nombreGuardia; }
    public void setNombreGuardia(String nombreGuardia) { this.nombreGuardia = nombreGuardia; }

    public String getInstalacionId() { return instalacionId; }
    public void setInstalacionId(String instalacionId) { this.instalacionId = instalacionId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCodigoPuntoQr() { return codigoPuntoQr; }
    public void setCodigoPuntoQr(String codigoPuntoQr) { this.codigoPuntoQr = codigoPuntoQr; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    @Exclude
    public boolean isSincronizado() { return sincronizado; }
    public void setSincronizado(boolean sincronizado) { this.sincronizado = sincronizado; }
}