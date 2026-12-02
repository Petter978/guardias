package com.stomas.guardias.ui.guardia;

import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.stomas.guardias.R;
import com.stomas.guardias.viewmodel.NovedadViewModel;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class NovedadFragment extends Fragment {

    private static final String ARG_USUARIO_ID = "usuario_id";
    private static final String ARG_INSTALACION_ID = "instalacion_id";

    private NovedadViewModel novedadViewModel;

    // Vistas del formulario
    private TextInputEditText etTituloNovedad;
    private TextInputEditText etDescripcionNovedad;
    private RadioGroup rgPrioridad;
    private ImageView ivPreviewFoto;
    private MaterialButton btnAdjuntarFoto;
    private MaterialButton btnGuardarNovedad;

    private String usuarioId = "guardia_demo";
    private String instalacionId = "inst_bodega_01";
    private String rutaFotoActual = null;
    private Uri uriFotoTemporal = null;

    private MaterialButton btnCancelarNovedad;

    public static NovedadFragment newInstance(String usuarioId, String instalacionId) {
        NovedadFragment fragment = new NovedadFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USUARIO_ID, usuarioId);
        args.putString(ARG_INSTALACION_ID, instalacionId);
        fragment.setArguments(args);
        return fragment;
    }

    private final ActivityResultLauncher<Uri> tomarFotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), exito -> {
                if (exito && uriFotoTemporal != null) {
                    ivPreviewFoto.setVisibility(View.VISIBLE);
                    ivPreviewFoto.setImageURI(uriFotoTemporal);
                } else {
                    rutaFotoActual = null;
                }
            });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            usuarioId = getArguments().getString(ARG_USUARIO_ID, "guardia_demo");
            instalacionId = getArguments().getString(ARG_INSTALACION_ID, "inst_bodega_01");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_novedad, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Enlazar componentes visuales
        etTituloNovedad = view.findViewById(R.id.etTituloNovedad);
        etDescripcionNovedad = view.findViewById(R.id.etDescripcionNovedad);
        rgPrioridad = view.findViewById(R.id.rgPrioridad);
        ivPreviewFoto = view.findViewById(R.id.ivPreviewFoto);
        btnAdjuntarFoto = view.findViewById(R.id.btnAdjuntarFoto);
        btnGuardarNovedad = view.findViewById(R.id.btnGuardarNovedad);

        novedadViewModel = new ViewModelProvider(this).get(NovedadViewModel.class);
        observarViewModel();

        btnAdjuntarFoto.setOnClickListener(v -> abrirCamara());

        btnGuardarNovedad.setOnClickListener(v -> {
            String titulo = etTituloNovedad.getText() != null
                    ? etTituloNovedad.getText().toString() : "";
            String descripcion = etDescripcionNovedad.getText() != null
                    ? etDescripcionNovedad.getText().toString() : "";
            String prioridad = obtenerPrioridadSeleccionada();

            novedadViewModel.guardarNovedad(
                    usuarioId,
                    instalacionId,
                    titulo,
                    descripcion,
                    prioridad,
                    rutaFotoActual
            );
        });

        btnCancelarNovedad = view.findViewById(R.id.btnCancelarNovedad);

        btnCancelarNovedad.setOnClickListener(v -> {
            // Eliminar archivo temporal si el usuario habia tomado una foto antes de cancelar
            if (rutaFotoActual != null) {
                File archivoTemporal = new File(rutaFotoActual);
                if (archivoTemporal.exists()) {
                    archivoTemporal.delete();
                }
            }
            Toast.makeText(requireContext(), "Reporte cancelado", Toast.LENGTH_SHORT).show();
            getParentFragmentManager().popBackStack();
        });
    }

    private void observarViewModel() {
        novedadViewModel.getMensajeEstado().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
            }
        });

        novedadViewModel.getNovedadGuardada().observe(getViewLifecycleOwner(), guardada -> {
            if (guardada != null && guardada) {
                getParentFragmentManager().popBackStack();
            }
        });
    }

    private String obtenerPrioridadSeleccionada() {
        int idSeleccionado = rgPrioridad.getCheckedRadioButtonId();
        if (idSeleccionado == R.id.rbCritica) {
            return "CRITICA";
        } else if (idSeleccionado == R.id.rbMedia) {
            return "MEDIA";
        }
        return "BAJA";
    }

    private void abrirCamara() {
        try {
            File directorioFotos = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File archivoFoto = File.createTempFile(
                    "NOVEDAD_" + UUID.randomUUID().toString(),
                    ".jpg",
                    directorioFotos
            );
            rutaFotoActual = archivoFoto.getAbsolutePath();

            uriFotoTemporal = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".fileprovider",
                    archivoFoto
            );

            tomarFotoLauncher.launch(uriFotoTemporal);
        } catch (IOException e) {
            Toast.makeText(requireContext(), "No se pudo crear archivo de imagen", Toast.LENGTH_SHORT).show();
        }
    }

}