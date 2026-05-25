package com.tfg.progestia.main;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tfg.progestia.R;
import com.tfg.progestia.modules.calendario.Calendario_Fragment;
import com.tfg.progestia.modules.habitos.Habitos_Fragment;
import com.tfg.progestia.modules.notas.Notas_Fragment;
import com.tfg.progestia.modules.pomodoro.Pomodoro_Fragment;
import com.tfg.progestia.modules.tareas.Tareas_Fragment;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ProgestiaActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private ActivityResultLauncher<String> exportLauncher;
    private ActivityResultLauncher<String[]> importLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("ThemePrefs", MODE_PRIVATE);
        boolean isDarkTheme = prefs.getBoolean("isDark", true);

        if (isDarkTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progestia);

        // ¡ACTIVA EL RECORDATORIO DIARIO DE HÁBITOS AQUÍ!
        com.tfg.progestia.common.AlarmHelper.programarRecordatorioHabitosDiario(this);

        // Lanzadores de archivos
        exportLauncher = registerForActivityResult(new ActivityResultContracts.CreateDocument("application/octet-stream"), uri -> {
            if (uri != null) exportarBaseDeDatos(uri);
        });

        importLauncher = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) importarBaseDeDatos(uri);
        });

        ImageButton btnSun = findViewById(R.id.btn_theme_sun);
        ImageButton btnMoon = findViewById(R.id.btn_theme_moon);
        ImageButton btnBackup = findViewById(R.id.btn_backup);

        btnSun.setAlpha(isDarkTheme ? 0.4f : 1.0f);
        btnMoon.setAlpha(isDarkTheme ? 1.0f : 0.4f);

        btnSun.setOnClickListener(v -> {
            prefs.edit().putBoolean("isDark", false).apply();
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        });

        btnMoon.setOnClickListener(v -> {
            prefs.edit().putBoolean("isDark", true).apply();
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        });

        if (btnBackup != null) {
            btnBackup.setOnClickListener(this::mostrarMenuBackup);
        }

        bottomNav = findViewById(R.id.bottom_navigation);
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_calendario);
            reemplazarFragmento(new Calendario_Fragment());
        }
        configurarNavegacion();
    }

    private void mostrarMenuBackup(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        popup.getMenu().add(0, 1, 0, "Importar Datos");
        popup.getMenu().add(0, 2, 0, "Exportar Datos");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                importLauncher.launch(new String[]{"application/octet-stream"});
                return true;
            } else if (item.getItemId() == 2) {
                exportLauncher.launch("progestia_backup.db");
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void exportarBaseDeDatos(Uri uriDestino) {
        try {
            File dbFile = getDatabasePath("progestia.db");
            InputStream in = new FileInputStream(dbFile);
            OutputStream out = getContentResolver().openOutputStream(uriDestino);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) out.write(buffer, 0, length);
            in.close();
            if (out != null) out.close();
            Toast.makeText(this, "Datos exportados correctamente", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error al exportar", Toast.LENGTH_SHORT).show();
        }
    }

    private void importarBaseDeDatos(Uri uriOrigen) {
        try {
            File dbFile = getDatabasePath("progestia.db");
            InputStream in = getContentResolver().openInputStream(uriOrigen);
            OutputStream out = new FileOutputStream(dbFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) out.write(buffer, 0, length);
            if (in != null) in.close();
            out.close();
            Toast.makeText(this, "Importación exitosa. Reiniciando...", Toast.LENGTH_SHORT).show();
            recreate();
        } catch (Exception e) {
            Toast.makeText(this, "Error al importar", Toast.LENGTH_SHORT).show();
        }
    }

    private void configurarNavegacion() {
        TextView tvModuloTitulo = findViewById(R.id.tv_modulo_titulo);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment seleccionado = null;
            String nombreModulo = "";
            int id = item.getItemId();

            if (id == R.id.nav_notas) { seleccionado = new Notas_Fragment(); nombreModulo = "Notas"; }
            else if (id == R.id.nav_tareas) { seleccionado = new Tareas_Fragment(); nombreModulo = "Tareas"; }
            else if (id == R.id.nav_calendario) { seleccionado = new Calendario_Fragment(); nombreModulo = "Calendario"; }
            else if (id == R.id.nav_habitos) { seleccionado = new Habitos_Fragment(); nombreModulo = "Hábitos"; }
            else if (id == R.id.nav_pomodoro) { seleccionado = new Pomodoro_Fragment(); nombreModulo = "Pomodoro"; }

            if (seleccionado != null) {
                tvModuloTitulo.setText(nombreModulo);
                reemplazarFragmento(seleccionado);
                return true;
            }
            return false;
        });
    }

    private void reemplazarFragmento(Fragment fragmento) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.content_frame, fragmento)
                .commit();
    }
}