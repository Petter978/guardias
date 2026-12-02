package com.stomas.guardias.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.firebase.firestore.Exclude;

@Entity(tableName = "novedades")
public class Novedad {

    @PrimaryKey
    @NonNull
    private String id;

    private String usuarioId;
    private String instalacionId;
    private String titulo;
    private String descripcion;
    private String prioridad; // "BAJA", "MEDIA", "CRITICA"
    private String fotoUrlNube; // URL publica de Firebase Storage
    private long timestamp;

    @Exclude
    private String rutaFotoLocal; // Ruta en el telefono antes de subirla

    @Exclude
    private boolean sincronizado;

    public Novedad() {
        this.id = "";
    }

    @Ignore
    public Novedad(@NonNull String id, String usuarioId, String instalacionId,
                   String titulo, String descripcion, String prioridad,
                   String rutaFotoLocal, long timestamp, boolean sincronizado) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.instalacionId = instalacionId;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.rutaFotoLocal = rutaFotoLocal;
        this.timestamp = timestamp;
        this.sincronizado = sincronizado;
    }

    // Getters y Setters
    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getInstalacionId() { return instalacionId; }
    public void setInstalacionId(String instalacionId) { this.instalacionId = instalacionId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getFotoUrlNube() { return fotoUrlNube; }
    public void setFotoUrlNube(String fotoUrlNube) { this.fotoUrlNube = fotoUrlNube; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Exclude
    public String getRutaFotoLocal() { return rutaFotoLocal; }
    public void setRutaFotoLocal(String rutaFotoLocal) { this.rutaFotoLocal = rutaFotoLocal; }

    @Exclude
    public boolean isSincronizado() { return sincronizado; }
    public void setSincronizado(boolean sincronizado) { this.sincronizado = sincronizado; }
}
