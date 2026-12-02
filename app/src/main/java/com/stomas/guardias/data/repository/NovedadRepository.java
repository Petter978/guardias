package com.stomas.guardias.data.repository;

import android.content.Context;
import android.net.Uri;

import androidx.lifecycle.LiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.stomas.guardias.data.local.AppDatabase;
import com.stomas.guardias.data.local.NovedadDao;
import com.stomas.guardias.model.Novedad;
import com.stomas.guardias.utils.NetworkUtils;

import java.io.File;
import java.util.List;

public class NovedadRepository {

    private final NovedadDao novedadDao;
    private final FirebaseFirestore firestore;
    private final FirebaseStorage storage;
    private final Context appContext;

    public NovedadRepository(Context context) {
        this.appContext = context.getApplicationContext();
        AppDatabase db = AppDatabase.getDatabase(this.appContext);
        this.novedadDao = db.novedadDao();
        this.firestore = FirebaseFirestore.getInstance();
        this.storage = FirebaseStorage.getInstance();
    }

    public LiveData<List<Novedad>> obtenerNovedadesInstalacion(String instalacionId) {
        return novedadDao.obtenerNovedadesPorInstalacion(instalacionId);
    }

    public void registrarNovedad(Novedad novedad) {
        novedad.setSincronizado(false);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            // 1. Guardar localmente en SQLite (Room)
            novedadDao.insertar(novedad);

            // 2. Subir a la nube si hay internet
            if (NetworkUtils.hayConexion(appContext)) {
                if (novedad.getRutaFotoLocal() != null && !novedad.getRutaFotoLocal().isEmpty()) {
                    subirFotoYGuardarFirestore(novedad);
                } else {
                    guardarEnFirestore(novedad, null);
                }
            }
        });
    }

    private void subirFotoYGuardarFirestore(Novedad novedad) {
        File archivoFoto = new File(novedad.getRutaFotoLocal());
        if (!archivoFoto.exists()) {
            guardarEnFirestore(novedad, null);
            return;
        }

        StorageReference fotoRef = storage.getReference()
                .child("novedades/" + novedad.getId() + ".jpg");

        fotoRef.putFile(Uri.fromFile(archivoFoto))
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return fotoRef.getDownloadUrl();
                })
                .addOnSuccessListener(uriDescarga -> {
                    String urlPublica = uriDescarga.toString();
                    novedad.setFotoUrlNube(urlPublica);
                    guardarEnFirestore(novedad, urlPublica);
                });
    }

    private void guardarEnFirestore(Novedad novedad, String urlFoto) {
        firestore.collection("novedades")
                .document(novedad.getId())
                .set(novedad)
                .addOnSuccessListener(unused ->
                        AppDatabase.databaseWriteExecutor.execute(() ->
                                novedadDao.marcarComoSincronizada(novedad.getId(), urlFoto)
                        )
                );
    }
}