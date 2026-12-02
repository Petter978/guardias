package com.stomas.guardias.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.stomas.guardias.model.Novedad;

import java.util.List;

@Dao
public interface NovedadDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertar(Novedad novedad);

    @Query("SELECT * FROM novedades WHERE instalacionId = :instalacionId ORDER BY timestamp DESC")
    LiveData<List<Novedad>> obtenerNovedadesPorInstalacion(String instalacionId);

    @Query("SELECT * FROM novedades WHERE sincronizado = 0")
    List<Novedad> obtenerPendientesSincronizacion();

    @Query("UPDATE novedades SET sincronizado = 1, fotoUrlNube = :fotoUrl WHERE id = :novedadId")
    void marcarComoSincronizada(String novedadId, String fotoUrl);
}