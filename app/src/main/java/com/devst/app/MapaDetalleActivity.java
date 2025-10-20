package com.devst.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MapaDetalleActivity extends AppCompatActivity {

    private TextView tvLugar, tvCoordenadas;
    private Button btnLlamar, btnEscanearQR, btnVolver;

    // Launcher moderno para capturar el resultado del escáner QR
    private final ActivityResultLauncher<Intent> qrLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String contenido = result.getData().getStringExtra("SCAN_RESULT");
                    if (contenido == null) {
                        // Algunos escáneres devuelven el texto en extras distintos; fallback simple:
                        contenido = String.valueOf(result.getData().getData());
                    }
                    Toast.makeText(this, "QR detectado: " + contenido, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa_detalle);

        // Referencias UI
        tvLugar       = findViewById(R.id.tvLugar);
        tvCoordenadas = findViewById(R.id.tvCoordenadas);
        btnLlamar     = findViewById(R.id.btnLlamar);
        btnEscanearQR = findViewById(R.id.btnEscanearQR);
        btnVolver     = findViewById(R.id.btnVolver);

        // 1) Recibir datos desde la Activity que abre este detalle
        Intent intent = getIntent();
        String lugar = intent.getStringExtra("lugar");
        String coordenadas = intent.getStringExtra("coordenadas");

        tvLugar.setText(lugar != null ? "📍 " + lugar : "📍 Lugar no especificado");
        tvCoordenadas.setText(coordenadas != null ? "Lat/Lon: " + coordenadas : "Lat/Lon: —");

        // 2) Implícito: marcador telefónico (sin permisos peligrosos)
        btnLlamar.setOnClickListener(v -> {
            Uri numero = Uri.parse("tel:+56224810700"); // cambia por el contacto que quieras
            Intent dial = new Intent(Intent.ACTION_DIAL, numero);
            startActivity(dial);
        });

        // 3) Implícito: escanear código QR (ZXing / Google Lens)
        btnEscanearQR.setOnClickListener(v -> {
            try {
                // ZXing intent clásico
                Intent scan = new Intent("com.google.zxing.client.android.SCAN");
                scan.putExtra("SCAN_MODE", "QR_CODE_MODE");
                qrLauncher.launch(scan);
            } catch (Exception e) {
                // Si no hay app de escaneo, redirige a instalar ZXing
                Toast.makeText(this, "Instala un lector QR (ZXing o Google Lens)", Toast.LENGTH_LONG).show();
                Uri market = Uri.parse("market://details?id=com.google.zxing.client.android");
                startActivity(new Intent(Intent.ACTION_VIEW, market));
            }
        });

        // 4) Volver
        btnVolver.setOnClickListener(v -> finish());
    }
}

