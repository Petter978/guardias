package com.stomas.guardias.ui.supervisor;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.stomas.guardias.data.repository.AuthRepository;
import com.stomas.guardias.databinding.ActivitySupervisorMainBinding;
import com.stomas.guardias.ui.auth.LoginActivity;
import com.stomas.guardias.ui.guardia.HistorialAdapter;
import com.stomas.guardias.viewmodel.SupervisorViewModel;

public class SupervisorMainActivity extends AppCompatActivity {

    private ActivitySupervisorMainBinding binding;
    private SupervisorViewModel supervisorViewModel;
    private HistorialAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySupervisorMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new HistorialAdapter();
        binding.rvMarcajesSupervisor.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMarcajesSupervisor.setAdapter(adapter);

        supervisorViewModel = new ViewModelProvider(this).get(SupervisorViewModel.class);
        supervisorViewModel.getMarcajesTiempoReal().observe(this, marcajes -> {
            int total = (marcajes != null) ? marcajes.size() : 0;
            binding.tvResumenSupervision.setText("Ultimos registros recibidos: " + total);
            adapter.submitList(marcajes);
        });

        binding.btnCerrarSesionSupervisor.setOnClickListener(v -> {
            new AuthRepository().cerrarSesion();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}