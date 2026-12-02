package com.stomas.guardias.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.firebase.firestore.FirebaseFirestore;
import com.stomas.guardias.data.local.AppDatabase;
import com.stomas.guardias.data.local.MarcajeDao;
import com.stomas.guardias.model.MarcajeAsistencia;
import com.stomas.guardias.utils.NetworkUtils;
import com.stomas.guardias.worker.SyncOfflineWorker;

import java.util.List;

public class TurnoRepository {

    private final MarcajeDao marcajeDao;
    private final FirebaseFirestore firestore;
    private final Context appContext;

    public TurnoRepository(Context context) {
        this.appContext = context.getApplicationContext();
        AppDatabase db = AppDatabase.getDatabase(this.appContext);
        this.marcajeDao = db.marcajeDao();
        this.firestore = FirebaseFirestore.getInstance();
    }

    // Expone el historial local en tiempo real hacia el ViewModel
    public LiveData<List<MarcajeAsistencia>> obtenerHistorialGuardia(String usuarioId) {
        return marcajeDao.obtenerHistorialPorUsuario(usuarioId);
    }

    // Guarda el marcaje localmente y gestiona su subida a la nube
    public void registrarMarcaje(MarcajeAsistencia marcaje) {
        marcaje.setSincronizado(false);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            // 1. Persistencia inmediata en SQLite (Room)
            marcajeDao.insertar(marcaje);

            // 2. Intento de envio a Firestore si hay internet
            if (NetworkUtils.hayConexion(appContext)) {
                subirAFirestore(marcaje);
            } else {
                programarSincronizacionOffline();
            }
        });
    }

    private void subirAFirestore(MarcajeAsistencia marcaje) {
        firestore.collection("marcajes")
                .document(marcaje.getId())
                .set(marcaje)
                .addOnSuccessListener(unused -> {
                    // Actualizar estado local a sincronizado = true
                    AppDatabase.databaseWriteExecutor.execute(() ->
                            marcajeDao.marcarComoSincronizado(marcaje.getId())
                    );
                })
                .addOnFailureListener(e -> {
                    // Si falla la red en medio del envio, delegar al Worker
                    programarSincronizacionOffline();
                });
    }

    private void programarSincronizacionOffline() {
        Constraints restricciones = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest syncRequest = new OneTimeWorkRequest.Builder(SyncOfflineWorker.class)
                .setConstraints(restricciones)
                .build();

        // KEEP evita duplicar tareas si el guardia hace varios marcajes sin senal
        WorkManager.getInstance(appContext).enqueueUniqueWork(
                "sync_marcajes_pendientes",
                ExistingWorkPolicy.KEEP,
                syncRequest
        );
    }
}