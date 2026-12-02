package com.stomas.guardias;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.stomas.guardias.data.repository.AuthRepository;
import com.stomas.guardias.databinding.ActivityMainBinding;
import com.stomas.guardias.ui.auth.LoginActivity;
import com.stomas.guardias.ui.guardia.TurnoFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Recuperar datos reales enviados desde LoginActivity
        String usuarioId = getIntent().getStringExtra("USUARIO_ID");
        String nombreUsuario = getIntent().getStringExtra("NOMBRE_USUARIO");
        String instalacionId = getIntent().getStringExtra("INSTALACION_ID");

        // Valores de respaldo en caso de abrir MainActivity directamente en pruebas
        if (usuarioId == null) usuarioId = "guardia_demo";
        if (nombreUsuario == null) nombreUsuario = "Guardia Turno";
        if (instalacionId == null) instalacionId = "inst_bodega_01";

        if (savedInstanceState == null) {
            TurnoFragment turnoFragment = TurnoFragment.newInstance(
                    usuarioId,
                    nombreUsuario,
                    instalacionId
            );

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, turnoFragment)
                    .commit();
        }

        binding.btnCerrarSesionGuardia.setOnClickListener(v -> {
            new AuthRepository().cerrarSesion();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}