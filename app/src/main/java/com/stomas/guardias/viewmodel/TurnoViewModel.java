package com.stomas.guardias.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.stomas.guardias.data.repository.TurnoRepository;
import com.stomas.guardias.model.MarcajeAsistencia;
import com.stomas.guardias.utils.LocationHelper;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class TurnoViewModel extends AndroidViewModel {

    private final TurnoRepository turnoRepository;

    // Estados observables para la interfaz de usuario (UI)
    private final MutableLiveData<Boolean> dentroDeGeocerca = new MutableLiveData<>(false);
    private final MutableLiveData<Float> distanciaActualMetros = new MutableLiveData<>();
    private final MutableLiveData<String> mensajeEstado = new MutableLiveData<>();

    // Ultimas coordenadas validas recibidas desde el GPS
    private double ultimaLatitud = 0.0;
    private double ultimaLongitud = 0.0;

    public TurnoViewModel(@NonNull Application application) {
        super(application);
        this.turnoRepository = new TurnoRepository(application);
    }

    public LiveData<Boolean> getDentroDeGeocerca() {
        return dentroDeGeocerca;
    }

    public LiveData<Float> getDistanciaActualMetros() {
        return distanciaActualMetros;
    }

    public LiveData<String> getMensajeEstado() {
        return mensajeEstado;
    }

    public LiveData<List<MarcajeAsistencia>> obtenerHistorial(String usuarioId) {
        return turnoRepository.obtenerHistorialGuardia(usuarioId);
    }

    // Se llama cada vez que el GPS del dispositivo entrega una nueva ubicacion
    public void actualizarUbicacionGuardia(double latGuardia, double lonGuardia,
                                           double latInstalacion, double lonInstalacion,
                                           float radioPermitidoMetros) {
        this.ultimaLatitud = latGuardia;
        this.ultimaLongitud = lonGuardia;

        float distancia = LocationHelper.calcularDistanciaMetros(
                latGuardia, lonGuardia,
                latInstalacion, lonInstalacion
        );
        distanciaActualMetros.setValue(distancia);

        boolean permitido = distancia <= radioPermitidoMetros;
        dentroDeGeocerca.setValue(permitido);

        if (permitido) {
            mensajeEstado.setValue(String.format(
                    Locale.US,
                    "En rango permitido (%.1f m de la instalacion)",
                    distancia
            ));
        } else {
            mensajeEstado.setValue(String.format(
                    Locale.US,
                    "Fuera de perimetro: estas a %.1f m (maximo %.0f m)",
                    distancia, radioPermitidoMetros
            ));
        }
    }

    // Registra ENTRADA o SALIDA validando que la geocerca este activa
    public void registrarMarcajeTurno(String usuarioId, String nombreGuardia,
                                      String instalacionId, String tipoMarcaje) {
        Boolean permitido = dentroDeGeocerca.getValue();

        if (permitido == null || !permitido) {
            mensajeEstado.setValue("Error: Debes estar dentro del perimetro para marcar turno.");
            return;
        }

        MarcajeAsistencia nuevoMarcaje = new MarcajeAsistencia(
                UUID.randomUUID().toString(),
                usuarioId,
                nombreGuardia,
                instalacionId,
                tipoMarcaje, // "ENTRADA" o "SALIDA"
                null,
                System.currentTimeMillis(),
                ultimaLatitud,
                ultimaLongitud,
                false
        );

        turnoRepository.registrarMarcaje(nuevoMarcaje);
        mensajeEstado.setValue("Marcaje de " + tipoMarcaje + " registrado correctamente.");
    }
}