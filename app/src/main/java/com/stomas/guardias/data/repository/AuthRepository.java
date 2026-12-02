package com.stomas.guardias.data.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.stomas.guardias.model.Usuario;

public class AuthRepository {

    public interface AuthCallback {
        void onExito(Usuario usuario);
        void onError(String mensajeError);
    }

    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;

    public AuthRepository() {
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.firestore = FirebaseFirestore.getInstance();
    }

    public void iniciarSesion(String correo, String password, AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(correo, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser != null) {
                        obtenerPerfilUsuario(firebaseUser.getUid(), callback);
                    } else {
                        callback.onError("No se pudo obtener el usuario autenticado");
                    }
                })
                .addOnFailureListener(e ->
                        callback.onError("Credenciales incorrectas o error de red: " + e.getMessage())
                );
    }

    private void obtenerPerfilUsuario(String uid, AuthCallback callback) {
        firestore.collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Usuario usuario = documentSnapshot.toObject(Usuario.class);
                        if (usuario != null) {
                            usuario.setId(uid);
                            callback.onExito(usuario);
                        } else {
                            callback.onError("Error al leer los datos del perfil");
                        }
                    } else {
                        callback.onError("El usuario no tiene un perfil asignado en Firestore");
                    }
                })
                .addOnFailureListener(e ->
                        callback.onError("Error al consultar perfil: " + e.getMessage())
                );
    }

    public void cerrarSesion() {
        firebaseAuth.signOut();
    }
}