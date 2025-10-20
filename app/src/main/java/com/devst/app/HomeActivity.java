package com.devst.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class HomeActivity extends AppCompatActivity {

    private TextView tvBienvenida;
    private ImageView imgPreview;
    private Uri ultimaImagenUri = null;

    // Selector de imagen (implícito) → luego abrimos GaleriaActivity (explícito)
    private final ActivityResultLauncher<String> seleccionarImagenLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    ultimaImagenUri = uri;
                    if (imgPreview != null) imgPreview.setImageURI(uri);

                    Intent i = new Intent(this, GaleriaActivity.class);
                    i.putExtra("imagen_uri", uri.toString());
                    startActivity(i);
                } else {
                    Toast.makeText(this, "No se seleccionó imagen", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        // Toolbar + menú
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // ====== Referencias UI ======
        tvBienvenida = findViewById(R.id.tvBienvenida);
        imgPreview   = findViewById(R.id.imgPreview);

        Button btnAbrirMapa         = findViewById(R.id.btnAbrirMapa);
        Button btnDetallesMapa      = findViewById(R.id.btnDetallesMapa);
        Button btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);
        Button btnCrearEvento       = findViewById(R.id.btnCrearEvento);

        // (Opcional) Dato desde Login
        String emailUsuario = getIntent().getStringExtra("email_usuario");
        if (emailUsuario == null) emailUsuario = "";
        tvBienvenida.setText("Bienvenido: " + emailUsuario);

        // Abrir mapa (geo:)
        btnAbrirMapa.setOnClickListener(v -> {
            Uri ubicacion = Uri.parse("geo:-33.454293,-70.662523?q=Instituto+Santo+Tomás+Santiago+Centro");
            Intent mapa = new Intent(Intent.ACTION_VIEW, ubicacion);
            startActivity(mapa);
        });

        // Detalle del lugar (navegación interna)
        btnDetallesMapa.setOnClickListener(v -> {
            Intent i = new Intent(this, MapaDetalleActivity.class);
            i.putExtra("lugar", "Instituto Santo Tomás Santiago Centro");
            i.putExtra("coordenadas", "-33.454293, -70.662523");
            startActivity(i);
        });

        // Seleccionar imagen → abrir visor
        btnSeleccionarImagen.setOnClickListener(v ->
                seleccionarImagenLauncher.launch("image/*")
        );

        // Crear evento en Calendario → mostrar resumen
        btnCrearEvento.setOnClickListener(v -> {
            long inicio = System.currentTimeMillis() + 3_600_000; // +1h
            long fin    = inicio + 3_600_000;                    // +1h

            Intent insert = new Intent(Intent.ACTION_INSERT);
            insert.setData(CalendarContract.Events.CONTENT_URI);
            insert.putExtra(CalendarContract.Events.TITLE, "Entrega Evaluación Android");
            insert.putExtra(CalendarContract.Events.EVENT_LOCATION, "Instituto Santo Tomás - Santiago");
            insert.putExtra(CalendarContract.Events.DESCRIPTION, "Intents demo");
            insert.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio);
            insert.putExtra(CalendarContract.EXTRA_EVENT_END_TIME,   fin);
            startActivity(insert);

            Intent resumen = new Intent(this, EventoResumenActivity.class);
            resumen.putExtra("titulo", "Entrega Evaluación Android");
            resumen.putExtra("lugar",  "Instituto Santo Tomás - Santiago");
            resumen.putExtra("fecha",  "Hoy (+1h)");
            resumen.putExtra("descripcion", "Intents demo");
            startActivity(resumen);
        });
    }

    // ====== Menú superior ======
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu); // opción B (Mapa/Galería/Calendario/Docs/Salir)
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_mapa) {
            Intent i = new Intent(this, MapaDetalleActivity.class);
            i.putExtra("lugar", "Instituto Santo Tomás Santiago Centro");
            i.putExtra("coordenadas", "-33.454293, -70.662523");
            startActivity(i);
            return true;

        } else if (id == R.id.action_galeria) {
            seleccionarImagenLauncher.launch("image/*");
            return true;

        } else if (id == R.id.action_calendario) {
            long inicio = System.currentTimeMillis() + 3_600_000;
            long fin    = inicio + 3_600_000;

            Intent insert = new Intent(Intent.ACTION_INSERT);
            insert.setData(CalendarContract.Events.CONTENT_URI);
            insert.putExtra(CalendarContract.Events.TITLE, "Entrega Evaluación Android");
            insert.putExtra(CalendarContract.Events.EVENT_LOCATION, "Santo Tomás - Santiago");
            insert.putExtra(CalendarContract.Events.DESCRIPTION, "Intents demo desde menú");
            insert.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio);
            insert.putExtra(CalendarContract.EXTRA_EVENT_END_TIME,   fin);
            startActivity(insert);

            Intent r = new Intent(this, EventoResumenActivity.class);
            r.putExtra("titulo", "Entrega Evaluación Android");
            r.putExtra("lugar",  "Santo Tomás - Santiago");
            r.putExtra("fecha",  "Hoy (+1h)");
            r.putExtra("descripcion", "Intents demo desde menú");
            startActivity(r);
            return true;

        } else if (id == R.id.action_docs) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://developer.android.com/guide?hl=es-419")));
            return true;

        } else if (id == R.id.action_salir) {
            finishAffinity();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

