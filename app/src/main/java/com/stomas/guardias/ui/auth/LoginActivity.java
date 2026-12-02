package com.stomas.guardias.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.stomas.guardias.MainActivity;
import com.stomas.guardias.databinding.ActivityLoginBinding;
import com.stomas.guardias.model.Usuario;
import com.stomas.guardias.ui.supervisor.SupervisorMainActivity;
import com.stomas.guardias.viewmodel.LoginViewModel;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private LoginViewModel loginViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        observarViewModel();

        binding.btnIngresar.setOnClickListener(v -> {
            String correo = binding.etCorreo.getText() != null
                    ? binding.etCorreo.getText().toString() : "";
            String password = binding.etPassword.getText() != null
                    ? binding.etPassword.getText().toString() : "";
            loginViewModel.login(correo, password);
        });
    }

    private void observarViewModel() {
        loginViewModel.getCargando().observe(this, cargando -> {
            boolean enProceso = cargando != null && cargando;
            binding.progressLogin.setVisibility(enProceso ? View.VISIBLE : View.GONE);
            binding.btnIngresar.setEnabled(!enProceso);
        });

        loginViewModel.getErrorLogin().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        loginViewModel.getUsuarioAutenticado().observe(this, this::redirigirSegunRol);
    }

    private void redirigirSegunRol(Usuario usuario) {
        if (usuario == null) return;

        Intent intent;
        if ("SUPERVISOR".equalsIgnoreCase(usuario.getRol())) {
            intent = new Intent(this, SupervisorMainActivity.class);
        } else {
            intent = new Intent(this, MainActivity.class);
        }

        intent.putExtra("USUARIO_ID", usuario.getId());
        intent.putExtra("NOMBRE_USUARIO", usuario.getNombre());
        intent.putExtra("INSTALACION_ID", usuario.getInstalacionId());
        startActivity(intent);
        finish();
    }
}