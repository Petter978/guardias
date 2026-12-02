package com.stomas.guardias.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.stomas.guardias.data.repository.NovedadRepository;
import com.stomas.guardias.model.Novedad;

import java.util.UUID;

public class NovedadViewModel extends AndroidViewModel {

    private final NovedadRepository novedadRepository;
    private final MutableLiveData<String> mensajeEstado = new MutableLiveData<>();
    private final MutableLiveData<Boolean> novedadGuardada = new MutableLiveData<>(false);

    public NovedadViewModel(@NonNull Application application) {
        super(application);
        this.novedadRepository = new NovedadRepository(application);
    }

    public LiveData<String> getMensajeEstado() {
        return mensajeEstado;
    }

    public LiveData<Boolean> getNovedadGuardada() {
        return novedadGuardada;
    }

    public void guardarNovedad(String usuarioId, String instalacionId,
                               String titulo, String descripcion,
                               String prioridad, String rutaFotoLocal) {
        if (titulo == null || titulo.trim().isEmpty()) {
            mensajeEstado.setValue("Ingrese un titulo para la novedad");
            return;
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            mensajeEstado.setValue("Ingrese el detalle del incidente");
            return;
        }

        Novedad nuevaNovedad = new Novedad(
                UUID.randomUUID().toString(),
                usuarioId,
                instalacionId,
                titulo.trim(),
                descripcion.trim(),
                prioridad,
                rutaFotoLocal,
                System.currentTimeMillis(),
                false
        );

        novedadRepository.registrarNovedad(nuevaNovedad);
        mensajeEstado.setValue("Novedad registrada en bitacora");
        novedadGuardada.setValue(true);
    }
}