package com.tfg.progestia.main;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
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

public class ProgestiaActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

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

        ImageButton btnSun = findViewById(R.id.btn_theme_sun);
        ImageButton btnMoon = findViewById(R.id.btn_theme_moon);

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

        bottomNav = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_calendario);
            reemplazarFragmento(new Calendario_Fragment());
        }

        configurarNavegacion();
    }

    private void configurarNavegacion() {
        TextView tvModuloTitulo = findViewById(R.id.tv_modulo_titulo);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment seleccionado = null;
            String nombreModulo = "";
            int id = item.getItemId();

            if (id == R.id.nav_notas) {
                seleccionado = new Notas_Fragment();
                nombreModulo = "Notas";
            } else if (id == R.id.nav_tareas) {
                seleccionado = new Tareas_Fragment();
                nombreModulo = "Tareas";
            } else if (id == R.id.nav_calendario) {
                seleccionado = new Calendario_Fragment();
                nombreModulo = "Calendario";
            } else if (id == R.id.nav_habitos) {
                seleccionado = new Habitos_Fragment();
                nombreModulo = "Hábitos";
            } else if (id == R.id.nav_pomodoro) {
                seleccionado = new Pomodoro_Fragment();
                nombreModulo = "Pomodoro";
            }

            if (seleccionado != null) {
                tvModuloTitulo.setText(nombreModulo);
                reemplazarFragmento(seleccionado);
                return true;
            }
            return false;
        });
    }

    private void reemplazarFragmento(Fragment fragmento) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        transaction.replace(R.id.content_frame, fragmento);
        transaction.commit();
    }
}