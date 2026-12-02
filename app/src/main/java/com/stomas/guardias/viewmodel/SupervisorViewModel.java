package com.stomas.guardias.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.stomas.guardias.model.MarcajeAsistencia;

import java.util.ArrayList;
import java.util.List;

public class SupervisorViewModel extends ViewModel {

    private final FirebaseFirestore firestore;
    private final MutableLiveData<List<MarcajeAsistencia>> marcajesTiempoReal = new MutableLiveData<>();
    private ListenerRegistration listenerRegistration;

    public SupervisorViewModel() {
        this.firestore = FirebaseFirestore.getInstance();
        escucharMarcajesEnVivo();
    }

    public LiveData<List<MarcajeAsistencia>> getMarcajesTiempoReal() {
        return marcajesTiempoReal;
    }

    private void escucharMarcajesEnVivo() {
        listenerRegistration = firestore.collection("marcajes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) {
                        return;
                    }

                    List<MarcajeAsistencia> lista = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        MarcajeAsistencia marcaje = doc.toObject(MarcajeAsistencia.class);
                        if (marcaje != null) {
                            // Al venir desde Firestore ya esta confirmado en la nube
                            marcaje.setSincronizado(true);
                            // Muestra nombre del guardia junto al tipo de marcaje en la tarjeta
                            String guardia = marcaje.getNombreGuardia() != null
                                    ? marcaje.getNombreGuardia() : "Guardia";
                            marcaje.setTipo(guardia + " - " + marcaje.getTipo());
                            lista.add(marcaje);
                        }
                    }
                    marcajesTiempoReal.setValue(lista);
                });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}