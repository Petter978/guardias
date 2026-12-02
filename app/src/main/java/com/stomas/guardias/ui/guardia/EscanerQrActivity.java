package com.stomas.guardias.ui.guardia;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.stomas.guardias.databinding.ActivityEscanerQrBinding;
import com.stomas.guardias.viewmodel.RondaViewModel;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EscanerQrActivity extends AppCompatActivity {

    public static final String EXTRA_CODIGO_QR = "codigo_qr";
    public static final String EXTRA_PREFIJO_AUTORIZADO = "prefijo_autorizado";
    private static final String PREFIJO_POR_DEFECTO = "PUNTO_";

    private String prefijoAutorizado = PREFIJO_POR_DEFECTO;
    private boolean escaneoCompletado = false;
    private long ultimoAvisoRechazoMs = 0L;

    private ActivityEscanerQrBinding binding;
    private RondaViewModel rondaViewModel;
    private ExecutorService cameraExecutor;
    private BarcodeScanner barcodeScanner;
    private Camera camera;

    private boolean linternaEncendida = false;
    private boolean qrDetectado = false;

    // Datos recibidos por Intent desde TurnoFragment
    private String usuarioId;
    private String nombreGuardia;
    private String instalacionId;
    private double latitudActual;
    private double longitudActual;

    private final ActivityResultLauncher<String> requestCameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    iniciarCamara();
                } else {
                    Toast.makeText(this, "Permiso de camara requerido para escanear QR", Toast.LENGTH_LONG).show();
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEscanerQrBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String prefijoRecibido = getIntent().getStringExtra(EXTRA_PREFIJO_AUTORIZADO);
        if (prefijoRecibido != null && !prefijoRecibido.trim().isEmpty()) {
            prefijoAutorizado = prefijoRecibido.trim().toUpperCase();
        }

        // Recuperar datos de sesion y ubicacion enviados desde la pantalla anterior
        usuarioId = getIntent().getStringExtra("USUARIO_ID");
        nombreGuardia = getIntent().getStringExtra("NOMBRE_GUARDIA");
        instalacionId = getIntent().getStringExtra("INSTALACION_ID");
        latitudActual = getIntent().getDoubleExtra("LATITUD", 0.0);
        longitudActual = getIntent().getDoubleExtra("LONGITUD", 0.0);


        rondaViewModel = new ViewModelProvider(this).get(RondaViewModel.class);
        cameraExecutor = Executors.newSingleThreadExecutor();

        // Configurar ML Kit solo para codigos QR (mejora velocidad de deteccion)
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build();
        barcodeScanner = BarcodeScanning.getClient(options);

        observarViewModel();
        configurarBotones();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarCamara();
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA);
        }
    }

    private void observarViewModel() {
        rondaViewModel.getResultadoEscaneo().observe(this, mensaje -> {
            if (mensaje != null) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                finish(); // Cierra el escaner y vuelve al panel del guardia
            }
        });
    }

    private void validarCodigoDetectado(String valorCrudo) {
        if (escaneoCompletado || valorCrudo == null) {
            return;
        }

        String codigoNormalizado = valorCrudo.trim().toUpperCase();

        // 1. Verificar que comience con el prefijo autorizado de la instalacion
        if (!codigoNormalizado.startsWith(prefijoAutorizado)) {
            long ahora = System.currentTimeMillis();
            if (ahora - ultimoAvisoRechazoMs > 2500) {
                ultimoAvisoRechazoMs = ahora;
                Toast.makeText(
                        this,
                        "QR no autorizado. Debe iniciar con: " + prefijoAutorizado,
                        Toast.LENGTH_SHORT
                ).show();
            }
            return;
        }

        // 2. Codigo valido: bloquear lecturas duplicadas y devolver resultado
        escaneoCompletado = true;
        Intent data = new Intent();
        data.putExtra(EXTRA_CODIGO_QR, codigoNormalizado);
        setResult(RESULT_OK, data);
        finish();
    }

    private void configurarBotones() {
        binding.btnCancelar.setOnClickListener(v -> finish());

        binding.btnLinterna.setOnClickListener(v -> {
            if (camera != null && camera.getCameraInfo().hasFlashUnit()) {
                linternaEncendida = !linternaEncendida;
                camera.getCameraControl().enableTorch(linternaEncendida);
                binding.btnLinterna.setText(linternaEncendida ? "Apagar Linterna" : "Linterna");
            }
        });
    }

    private void iniciarCamara() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(cameraExecutor, this::analizarFotograma);

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                camera = cameraProvider.bindToLifecycle(
                        this, cameraSelector, preview, imageAnalysis
                );
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Error al iniciar la camara", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @SuppressLint("UnsafeOptInUsageError")
    private void analizarFotograma(@NonNull ImageProxy imageProxy) {
        if (qrDetectado || imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }

        InputImage inputImage = InputImage.fromMediaImage(
                imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees()
        );

        barcodeScanner.process(inputImage)
                .addOnSuccessListener(barcodes -> {
                    if (!barcodes.isEmpty() && !qrDetectado) {
                        String valorQr = barcodes.get(0).getRawValue();
                        if (valorQr != null && !valorQr.isEmpty()) {
                            qrDetectado = true;
                            rondaViewModel.registrarPuntoControl(
                                    usuarioId,
                                    nombreGuardia,
                                    instalacionId,
                                    valorQr,
                                    latitudActual,
                                    longitudActual
                            );
                        }
                    }
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        if (barcodeScanner != null) {
            barcodeScanner.close();
        }
    }
}