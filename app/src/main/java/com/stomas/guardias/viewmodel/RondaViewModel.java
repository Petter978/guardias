package com.stomas.guardias.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.stomas.guardias.data.repository.TurnoRepository;
import com.stomas.guardias.model.MarcajeAsistencia;

import java.util.UUID;

public class RondaViewModel extends AndroidViewModel {

    private final TurnoRepository turnoRepository;
    private final MutableLiveData<String> resultadoEscaneo = new MutableLiveData<>();

    public RondaViewModel(@NonNull Application application) {
        super(application);
        this.turnoRepository = new TurnoRepository(application);
    }

    public LiveData<String> getResultadoEscaneo() {
        return resultadoEscaneo;
    }

    public void registrarPuntoControl(String usuarioId, String nombreGuardia,
                                      String instalacionId, String codigoQr,
                                      double latitud, double longitud) {
        if (codigoQr == null || codigoQr.trim().isEmpty()) {
            resultadoEscaneo.setValue("Codigo QR vacio o invalido");
            return;
        }

        MarcajeAsistencia puntoRonda = new MarcajeAsistencia(
                UUID.randomUUID().toString(),
                usuarioId,
                nombreGuardia,
                instalacionId,
                "PUNTO_QR",
                codigoQr.trim(),
                System.currentTimeMillis(),
                latitud,
                longitud,
                false
        );

        turnoRepository.registrarMarcaje(puntoRonda);
        resultadoEscaneo.setValue("Punto registrado: " + codigoQr.trim());
    }
}