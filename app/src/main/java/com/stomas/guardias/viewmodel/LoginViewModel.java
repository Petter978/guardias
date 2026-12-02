package com.stomas.guardias.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.stomas.guardias.data.repository.AuthRepository;
import com.stomas.guardias.model.Usuario;

public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<Usuario> usuarioAutenticado = new MutableLiveData<>();
    private final MutableLiveData<String> errorLogin = new MutableLiveData<>();
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);

    public LoginViewModel() {
        this.authRepository = new AuthRepository();
    }

    public LiveData<Usuario> getUsuarioAutenticado() { return usuarioAutenticado; }
    public LiveData<String> getErrorLogin() { return errorLogin; }
    public LiveData<Boolean> getCargando() { return cargando; }

    public void login(String correo, String password) {
        if (correo == null || correo.trim().isEmpty() || password == null || password.isEmpty()) {
            errorLogin.setValue("Complete correo y contrasena");
            return;
        }

        cargando.setValue(true);
        authRepository.iniciarSesion(correo.trim(), password, new AuthRepository.AuthCallback() {
            @Override
            public void onExito(Usuario usuario) {
                cargando.setValue(false);
                usuarioAutenticado.setValue(usuario);
            }

            @Override
            public void onError(String mensajeError) {
                cargando.setValue(false);
                errorLogin.setValue(mensajeError);
            }
        });
    }
}