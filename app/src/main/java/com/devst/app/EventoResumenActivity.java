package com.devst.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class EventoResumenActivity extends AppCompatActivity {

    private String titulo, lugar, fecha, descripcion;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evento_resumen);

        // Toolbar (icono back)
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // UI
        TextView tvTitulo = findViewById(R.id.tvTitulo);
        TextView tvLugar  = findViewById(R.id.tvLugar);
        TextView tvFecha  = findViewById(R.id.tvFecha);
        TextView tvDesc   = findViewById(R.id.tvDescripcion);

        MaterialButton btnAbrirCalendario  = findViewById(R.id.btnAbrirCalendario);
        MaterialButton btnCompartirEvento  = findViewById(R.id.btnCompartirEvento);
        MaterialButton btnEditarEvento     = findViewById(R.id.btnEditarEvento);

        // === Datos recibidos por Intent explícito ===
        Intent i = getIntent();
        titulo      = safeExtra(i, "titulo", "Evento sin título");
        lugar       = safeExtra(i, "lugar",  "—");
        fecha       = safeExtra(i, "fecha",  "—");              // p.ej. "15 Oct 2025, 10:00–12:00"
        descripcion = safeExtra(i, "descripcion", "—");

        // Pintar UI
        tvTitulo.setText("📅 " + titulo);
        tvLugar.setText("📍 " + lugar);
        tvFecha.setText("🕒 " + fecha);
        tvDesc.setText("📝 " + descripcion);

        // === Abrir app de Calendario (visualización) ===
        btnAbrirCalendario.setOnClickListener(v -> {
            try {
                // Abre la app de calendario en la vista de tiempo actual
                Intent viewCal = new Intent(Intent.ACTION_VIEW)
                        .setData(Uri.parse("content://com.android.calendar/time/"));
                startActivity(viewCal);
            } catch (Exception e) {
                Toast.makeText(this, "No se pudo abrir el Calendario", Toast.LENGTH_SHORT).show();
            }
        });

        // === Compartir resumen del evento ===
        btnCompartirEvento.setOnClickListener(v -> {
            String shareTxt = buildShareText(titulo, lugar, fecha, descripcion);
            Intent share = new Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_SUBJECT, "Invitación: " + titulo)
                    .putExtra(Intent.EXTRA_TEXT, shareTxt);
            startActivity(Intent.createChooser(share, "Compartir evento con"));
        });

        // === Editar / Crear evento en Calendario (inserción genérica) ===
        btnEditarEvento.setOnClickListener(v -> {
            try {
                Intent insert = new Intent(Intent.ACTION_INSERT)
                        .setData(CalendarContract.Events.CONTENT_URI)
                        .putExtra(CalendarContract.Events.TITLE, titulo)
                        .putExtra(CalendarContract.Events.EVENT_LOCATION, lugar)
                        .putExtra(CalendarContract.Events.DESCRIPTION,
                                descripcion.equals("—") ? "" : descripcion);
                // Nota: Si tienes millis para inicio/fin, agrega:
                // insert.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis);
                // insert.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis);

                startActivity(insert);
            } catch (Exception e) {
                // Fallback: abre calendario si no hay app de edición compatible
                try {
                    Intent viewCal = new Intent(Intent.ACTION_VIEW)
                            .setData(Uri.parse("content://com.android.calendar/time/"));
                    startActivity(viewCal);
                } catch (Exception ex) {
                    Toast.makeText(this, "No hay app de Calendario compatible", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private String safeExtra(Intent i, String key, String def) {
        if (i == null) return def;
        String v = i.getStringExtra(key);
        return (v == null || v.trim().isEmpty()) ? def : v.trim();
    }

    private String buildShareText(String t, String l, String f, String d) {
        StringBuilder sb = new StringBuilder();
        sb.append("Evento: ").append(t).append('\n');
        sb.append("Lugar: ").append(l).append('\n');
        sb.append("Fecha: ").append(f);
        if (d != null && !"—".equals(d) && !d.trim().isEmpty()) {
            sb.append('\n').append("Descripción: ").append(d.trim());
        }
        return sb.toString();
    }
}
