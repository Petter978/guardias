package com.stomas.guardias.ui.guardia;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.stomas.guardias.R;
import com.stomas.guardias.databinding.FragmentTurnoBinding;
import com.stomas.guardias.ui.adapter.MarcajeAdapter;
import com.stomas.guardias.viewmodel.TurnoViewModel;

public class TurnoFragment extends Fragment {

    private static final String ARG_USUARIO_ID = "usuario_id";
    private static final String ARG_NOMBRE_GUARDIA = "nombre_guardia";
    private static final String ARG_INSTALACION_ID = "instalacion_id";

    private FragmentTurnoBinding binding;
    private TurnoViewModel turnoViewModel;
    private MarcajeAdapter marcajeAdapter;

    // Cliente GPS y coordenadas del puesto
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private double latitudActual = 0.0;
    private double longitudActual = 0.0;
    private boolean tieneUbicacion = false;

    // Coordenadas base de la instalacion (se recalibran con el boton Demo)
    private double latInstalacion = -33.44890;
    private double lonInstalacion = -70.66930;
    private final float radioPermitidoMetros = 50.0f;

    // Datos de sesion del guardia
    private String usuarioId = "guardia_demo";
    private String nombreGuardia = "Guardia Demo";
    private String instalacionId = "inst_bodega_01";

    public static TurnoFragment newInstance(String usuarioId, String nombreGuardia, String instalacionId) {
        TurnoFragment fragment = new TurnoFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USUARIO_ID, usuarioId);
        args.putString(ARG_NOMBRE_GUARDIA, nombreGuardia);
        args.putString(ARG_INSTALACION_ID, instalacionId);
        fragment.setArguments(args);
        return fragment;
    }

    // Launcher para recibir el resultado del escaner QR
    private final ActivityResultLauncher<Intent> escanerQrLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String codigoQr = result.getData().getStringExtra(EscanerQrActivity.EXTRA_CODIGO_QR);
                    if (codigoQr != null && !codigoQr.isEmpty()) {
                        turnoViewModel.registrarMarcajeTurno(
                                usuarioId,
                                nombreGuardia,
                                instalacionId,
                                "PUNTO QR: " + codigoQr
                        );
                    }
                }
            });

    // Launcher para solicitar permiso de camara
    private final ActivityResultLauncher<String> permisoCamaraLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    abrirEscanerQr();
                } else {
                    Toast.makeText(
                            requireContext(),
                            "Se requiere permiso de camara para escanear puntos QR",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });

    // Launcher para solicitar permiso de ubicacion GPS
    private final ActivityResultLauncher<String> permisoUbicacionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    iniciarActualizacionesUbicacion();
                } else {
                    binding.tvEstadoGeocerca.setText("Permiso de ubicacion GPS denegado");
                }
            });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            usuarioId = getArguments().getString(ARG_USUARIO_ID, "guardia_demo");
            nombreGuardia = getArguments().getString(ARG_NOMBRE_GUARDIA, "Guardia Demo");
            instalacionId = getArguments().getString(ARG_INSTALACION_ID, "inst_bodega_01");
        }
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTurnoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        turnoViewModel = new ViewModelProvider(this).get(TurnoViewModel.class);

        binding.tvSaludoGuardia.setText("Guardia: " + nombreGuardia);
        binding.tvNombreInstalacion.setText("Instalacion: " + instalacionId);

        configurarRecyclerView();
        configurarCallbackUbicacion();
        configurarBotones();
        observarViewModel();
    }

    private void configurarRecyclerView() {
        marcajeAdapter = new MarcajeAdapter();
        binding.rvHistorialMarcajes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistorialMarcajes.setAdapter(marcajeAdapter);
    }

    private void configurarCallbackUbicacion() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location ubicacion = locationResult.getLastLocation();
                if (ubicacion != null) {
                    latitudActual = ubicacion.getLatitude();
                    longitudActual = ubicacion.getLongitude();
                    tieneUbicacion = true;
                    turnoViewModel.actualizarUbicacionGuardia(
                            latitudActual,
                            longitudActual,
                            latInstalacion,
                            lonInstalacion,
                            radioPermitidoMetros
                    );
                }
            }
        };
    }

    private void configurarBotones() {
        // Calibrar puesto en coordenadas actuales para presentacion
        binding.btnFijarPuestoDemo.setOnClickListener(v -> {
            if (tieneUbicacion) {
                latInstalacion = latitudActual;
                lonInstalacion = longitudActual;
                turnoViewModel.actualizarUbicacionGuardia(
                        latitudActual,
                        longitudActual,
                        latInstalacion,
                        lonInstalacion,
                        radioPermitidoMetros
                );
                Toast.makeText(requireContext(), "Puesto calibrado en ubicacion actual", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Esperando senal GPS...", Toast.LENGTH_SHORT).show();
            }
        });

        // Marcaje de entrada con confirmacion
        binding.btnMarcarEntrada.setOnClickListener(v ->
                mostrarDialogoConfirmacion("ENTRADA")
        );

        // Marcaje de salida con confirmacion
        binding.btnMarcarSalida.setOnClickListener(v ->
                mostrarDialogoConfirmacion("SALIDA")
        );

        // Escaner QR de ronda
        binding.btnEscanearQr.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                abrirEscanerQr();
            } else {
                permisoCamaraLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        // Reporte de novedad
        binding.btnReportarNovedad.setOnClickListener(v -> {
            NovedadFragment novedadFragment = NovedadFragment.newInstance(usuarioId, instalacionId);
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, novedadFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void observarViewModel() {
        // Habilitacion de botones y color dinamico de tarjeta GPS
        turnoViewModel.getDentroDeGeocerca().observe(getViewLifecycleOwner(), permitido -> {
            boolean habilitado = permitido != null && permitido;
            binding.btnMarcarEntrada.setEnabled(habilitado);
            binding.btnMarcarSalida.setEnabled(habilitado);

            int colorBorde = ContextCompat.getColor(
                    requireContext(),
                    habilitado ? R.color.status_green_border : R.color.stroke_card_dark
            );
            int colorTexto = ContextCompat.getColor(
                    requireContext(),
                    habilitado ? R.color.status_green_emerald : R.color.status_amber_warning
            );

            binding.cardEstadoGps.setStrokeColor(colorBorde);
            binding.tvEstadoGeocerca.setTextColor(colorTexto);
        });

        // Mensajes de estado GPS y confirmacion de marcajes
        turnoViewModel.getMensajeEstado().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null || mensaje.isEmpty()) {
                return;
            }
            if (mensaje.startsWith("En rango") || mensaje.startsWith("Fuera de perimetro")) {
                binding.tvEstadoGeocerca.setText(mensaje);
            } else {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
            }
        });

        // Historial local del guardia en Room
        turnoViewModel.obtenerHistorial(usuarioId).observe(getViewLifecycleOwner(), lista -> {
            if (lista != null) {
                marcajeAdapter.submitList(lista);
                binding.tvContadorRegistros.setText("Registros en este dispositivo: " + lista.size());
            }
        });
    }

    private void mostrarDialogoConfirmacion(String tipoMarcaje) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Confirmar " + tipoMarcaje)
                .setMessage("Esta seguro que desea registrar su " + tipoMarcaje + " de turno en esta instalacion?")
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Confirmar", (dialog, which) ->
                        turnoViewModel.registrarMarcajeTurno(
                                usuarioId,
                                nombreGuardia,
                                instalacionId,
                                tipoMarcaje
                        )
                )
                .show();
    }

    private void abrirEscanerQr() {
        Intent intent = new Intent(requireContext(), EscanerQrActivity.class);
        intent.putExtra(EscanerQrActivity.EXTRA_PREFIJO_AUTORIZADO, "PUNTO_");
        escanerQrLauncher.launch(intent);
    }

    private void verificarPermisoUbicacion() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarActualizacionesUbicacion();
        } else {
            permisoUbicacionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    @SuppressLint("MissingPermission")
    private void iniciarActualizacionesUbicacion() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 4000L)
                .setMinUpdateIntervalMillis(2000L)
                .build();
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }

    @Override
    public void onResume() {
        super.onResume();
        verificarPermisoUbicacion();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}