package com.tfg.progestia.modules.habitos;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Habitos_Controller {
    private List<Habitos_Model> listaHabitos;
    private Habitos_Dao dao;

    public Habitos_Controller(Context context) {
        this.dao = new Habitos_Dao(context);
        this.listaHabitos = dao.listarHabitos();
        verificarYReiniciarRachas();
    }

    private void verificarYReiniciarRachas() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Date hoy = new Date();
        for (Habitos_Model h : listaHabitos) {
            if (h.getFecha_ultimo_cumplimiento().equals("Pendiente")) continue;
            try {
                Date ultimaFecha = sdf.parse(h.getFecha_ultimo_cumplimiento());
                long diffMillis = hoy.getTime() - ultimaFecha.getTime();
                long diffDays = TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
                boolean reiniciar = false;
                if (h.getPeriodicidad().equalsIgnoreCase("Diaria") && diffDays > 1) reiniciar = true;
                else if (h.getPeriodicidad().equalsIgnoreCase("Semanal") && diffDays > 7) reiniciar = true;
                else if (h.getPeriodicidad().equalsIgnoreCase("Mensual") && diffDays > 30) reiniciar = true;
                if (reiniciar) {
                    h.setRacha_actual(0);
                    dao.actualizarCumplimiento(h.getId_habito(), 0, h.getFecha_ultimo_cumplimiento());
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public List<Habitos_Model> obtenerHabitos() {
        return listaHabitos;
    }

    public List<Habitos_Model> filtrarHabitos(String periodicidad) {
        if (periodicidad.equals("Todos")) return listaHabitos;
        List<Habitos_Model> filtrada = new ArrayList<>();
        for (Habitos_Model h : listaHabitos) {
            if (h.getPeriodicidad().equalsIgnoreCase(periodicidad)) filtrada.add(h);
        }
        return filtrada;
    }

    public void guardarNuevoHabito(Habitos_Model habito) {
        long idGenerado = dao.insertarHabito(habito);
        habito.setId_habito((int) idGenerado);
        listaHabitos.add(habito);
    }

    public void actualizarHabito(Habitos_Model h) {
        dao.actualizarHabitoGeneral(h);
    }

    public void eliminarHabito(Habitos_Model habito) {
        dao.eliminarHabito(habito.getId_habito());
        listaHabitos.remove(habito);
    }

    public void procesarRegistroDiario(Habitos_Model habito) {
        int nuevaRacha = habito.getRacha_actual() + 1;
        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        dao.actualizarCumplimiento(habito.getId_habito(), nuevaRacha, fechaHoy);
        habito.setRacha_actual(nuevaRacha);
        habito.setFecha_ultimo_cumplimiento(fechaHoy);
    }
}