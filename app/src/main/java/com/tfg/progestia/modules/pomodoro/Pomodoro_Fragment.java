package com.tfg.progestia.modules.pomodoro;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.tfg.progestia.R;
import java.util.Locale;

public class Pomodoro_Fragment extends Fragment {

    private TextView tvTimer;
    private ProgressBar progressBar;
    private Spinner spSesiones, spFocus, spDescanso;
    private MaterialButton btnStart, btnPause, btnStop;

    private CountDownTimer countDownTimer;
    private Pomodoro_Controller controller;
    private boolean timerCorriendo = false;
    private long tiempoRestante;

    // Inicialización de la vista y configuración de eventos
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pomodoro, container, false);

        tvTimer = view.findViewById(R.id.tv_timer);
        progressBar = view.findViewById(R.id.pb_pomodoro);
        spSesiones = view.findViewById(R.id.sp_sesiones);
        spFocus = view.findViewById(R.id.sp_focus);
        spDescanso = view.findViewById(R.id.sp_descanso);
        btnStart = view.findViewById(R.id.btn_start);
        btnPause = view.findViewById(R.id.btn_pause);
        btnStop = view.findViewById(R.id.btn_stop);

        configurarSpinners();

        btnStart.setOnClickListener(v -> {
            if (!timerCorriendo) {
                if (controller == null) {
                    int sesiones = Integer.parseInt(spSesiones.getSelectedItem().toString());
                    int focus = Integer.parseInt(spFocus.getSelectedItem().toString());
                    int descanso = Integer.parseInt(spDescanso.getSelectedItem().toString());

                    controller = new Pomodoro_Controller(getContext(), sesiones, focus, descanso);
                    tiempoRestante = controller.getTiempoInicial();
                }
                iniciarTimer();
            }
        });

        btnPause.setOnClickListener(v -> pausarTimer());
        btnStop.setOnClickListener(v -> terminarPomodoro(false));

        return view;
    }

    // Configuración de los menús desplegables con las opciones de tiempo
    private void configurarSpinners() {
        Integer[] opcionesSesiones = {1, 2, 3, 4, 5};
        Integer[] opcionesFocus = {25, 30, 35, 40, 45, 50};
        Integer[] opcionesDescanso = {5, 10, 15, 20};

        spSesiones.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opcionesSesiones));
        spFocus.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opcionesFocus));
        spDescanso.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opcionesDescanso));
    }

    // Inicia o reanuda la cuenta atrás del temporizador
    private void iniciarTimer() {
        countDownTimer = new CountDownTimer(tiempoRestante, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tiempoRestante = millisUntilFinished;
                actualizarInterfaz();
            }

            @Override
            public void onFinish() {
                timerCorriendo = false;
                cambiarCiclo();
            }
        }.start();

        timerCorriendo = true;
        bloquearConfiguracion(true);
    }

    // Detiene temporalmente la ejecución del temporizador
    private void pausarTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            timerCorriendo = false;
        }
    }

    // Finaliza la sesión actual y restaura los valores por defecto
    private void terminarPomodoro(boolean guardadoExitoso) {
        pausarTimer();
        if (guardadoExitoso) {
            Toast.makeText(getContext(), "Sesión guardada en el historial", Toast.LENGTH_LONG).show();
        }
        controller = null;
        tiempoRestante = 0;
        tvTimer.setText("25:00");
        progressBar.setProgress(100);
        bloquearConfiguracion(false);
    }

    // Alterna lógicamente entre los periodos de concentración y descanso
    private void cambiarCiclo() {
        controller.alternarModo();
        if (controller.haTerminadoTodo()) {
            controller.registrarSesionCompleta();
            terminarPomodoro(true);
        } else {
            tiempoRestante = controller.getTiempoInicial();
            Toast.makeText(getContext(), controller.isEsModoFocus() ? "Modo Focus" : "Modo Descanso", Toast.LENGTH_SHORT).show();
            iniciarTimer();
        }
    }

    // Refresca los componentes visuales del temporizador y la barra de progreso
    private void actualizarInterfaz() {
        int minutos = (int) (tiempoRestante / 1000) / 60;
        int segundos = (int) (tiempoRestante / 1000) % 60;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos));

        if (controller != null) {
            float progreso = ((float) tiempoRestante / controller.getTiempoInicial()) * 100;
            progressBar.setProgress((int) progreso);
        }
    }

    // Habilita o deshabilita los controles de configuración según el estado
    private void bloquearConfiguracion(boolean bloquear) {
        spSesiones.setEnabled(!bloquear);
        spFocus.setEnabled(!bloquear);
        spDescanso.setEnabled(!bloquear);
    }
}