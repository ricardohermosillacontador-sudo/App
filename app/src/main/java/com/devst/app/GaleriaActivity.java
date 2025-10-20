package com.devst.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.MimeTypeMap;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;


import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class GaleriaActivity extends AppCompatActivity {

    private static final String KEY_URI = "imagen_uri";
    @Nullable private Uri imagenUri;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_galeria);

        // --- Views ---
        MaterialToolbar toolbar          = findViewById(R.id.toolbar);
        ImageView imgVista               = findViewById(R.id.imgVista);
        MaterialButton btnCompartir      = findViewById(R.id.btnCompartir);
        MaterialButton btnAbrirExternamente = findViewById(R.id.btnAbrirExternamente);
        MaterialButton btnCerrar         = findViewById(R.id.btnCerrar);

        // Toolbar: back
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // Recuperar URI (intent o estado)
        if (savedInstanceState != null && savedInstanceState.containsKey(KEY_URI)) {
            String s = savedInstanceState.getString(KEY_URI);
            if (s != null && !s.isEmpty()) imagenUri = Uri.parse(s);
        }
        if (imagenUri == null) {
            String s = getIntent().getStringExtra(KEY_URI);
            if (s != null && !s.isEmpty()) imagenUri = Uri.parse(s);
        }

        // Validar y mostrar
        if (imagenUri == null) {
            Toast.makeText(this, "No se recibió una imagen", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        imgVista.setImageURI(imagenUri);
        imgVista.setContentDescription("Imagen seleccionada");

        // Compartir
        btnCompartir.setOnClickListener(v -> {
            if (imagenUri == null) return;
            String mime = guessMime(imagenUri);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType(mime);
            share.putExtra(Intent.EXTRA_STREAM, imagenUri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Compartir imagen con"));
        });

        // Abrir con…
        btnAbrirExternamente.setOnClickListener(v -> {
            if (imagenUri == null) return;
            String mime = guessMime(imagenUri);
            Intent view = new Intent(Intent.ACTION_VIEW);
            view.setDataAndType(imagenUri, mime);
            view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(view, "Abrir imagen con"));
        });

        // Cerrar
        btnCerrar.setOnClickListener(v -> finish());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (imagenUri != null) outState.putString(KEY_URI, imagenUri.toString());
    }

    private String guessMime(Uri uri) {
        try {
            String byResolver = getContentResolver().getType(uri);
            if (byResolver != null && !byResolver.isEmpty()) return byResolver;
            String ext = MimeTypeMap.getFileExtensionFromUrl(uri.toString());
            String byExt = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
            return byExt != null ? byExt : "image/*";
        } catch (Exception e) {
            return "image/*";
        }
    }
}


