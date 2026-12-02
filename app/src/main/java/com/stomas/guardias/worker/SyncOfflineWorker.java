package com.stomas.guardias.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.stomas.guardias.data.local.AppDatabase;
import com.stomas.guardias.data.local.MarcajeDao;
import com.stomas.guardias.model.MarcajeAsistencia;

import java.util.List;

public class SyncOfflineWorker extends Worker {

    private final MarcajeDao marcajeDao;
    private final FirebaseFirestore firestore;

    public SyncOfflineWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        AppDatabase db = AppDatabase.getDatabase(context);
        this.marcajeDao = db.marcajeDao();
        this.firestore = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            List<MarcajeAsistencia> pendientes = marcajeDao.obtenerPendientesSincronizacion();

            for (MarcajeAsistencia marcaje : pendientes) {
                // Tasks.await bloquea este hilo secundario hasta confirmar subida en Firestore
                Tasks.await(
                        firestore.collection("marcajes")
                                .document(marcaje.getId())
                                .set(marcaje)
                );
                marcajeDao.marcarComoSincronizado(marcaje.getId());
            }

            return Result.success();
        } catch (Exception e) {
            // Si vuelve a caer la conexion, WorkManager reintentara automaticamente
            return Result.retry();
        }
    }
}