package com.stomas.guardias.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.stomas.guardias.model.MarcajeAsistencia;

import java.util.List;

@Dao
public interface MarcajeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertar(MarcajeAsistencia marcaje);

    @Query("SELECT * FROM marcajes_asistencia WHERE usuarioId = :usuarioId ORDER BY timestamp DESC")
    LiveData<List<MarcajeAsistencia>> obtenerHistorialPorUsuario(String usuarioId);

    // Obtiene todos los registros pendientes de subir a Firestore (para el Worker)
    @Query("SELECT * FROM marcajes_asistencia WHERE sincronizado = 0")
    List<MarcajeAsistencia> obtenerPendientesSincronizacion();

    // Marca un registro como sincronizado tras subirlo con exito
    @Query("UPDATE marcajes_asistencia SET sincronizado = 1 WHERE id = :marcajeId")
    void marcarComoSincronizado(String marcajeId);

    // Limpia registros antiguos ya sincronizados (ej. mayores a 7 dias)
    @Query("DELETE FROM marcajes_asistencia WHERE sincronizado = 1 AND timestamp < :limiteTiempo")
    void limpiarAntiguosSincronizados(long limiteTiempo);
}