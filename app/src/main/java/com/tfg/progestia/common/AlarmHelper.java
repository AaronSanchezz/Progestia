package com.tfg.progestia.common;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AlarmHelper {

    // Inicializa el recordatorio global diario de hábitos
    public static void programarRecordatorioHabitosDiario(Context context) {
        try {
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            Intent intent = new Intent(context, NotificationReceiver.class);
            intent.putExtra("titulo", "Progestia - Tus Hábitos");
            intent.putExtra("mensaje", "¡No olvides completar tus hábitos pendientes de hoy!");
            intent.putExtra("id", 9999);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context, 9999, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, 20);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);

            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Gestiona las alertas de las tareas (24h antes y mismo día)
    @SuppressLint("ScheduleExactAlarm")
    public static void programarAlarmaTarea(Context context, int idTarea, String tituloTarea, String fechaLimite) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = sdf.parse(fechaLimite);

            if (date != null) {
                AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

                Calendar cal24h = Calendar.getInstance();
                cal24h.setTime(date);
                cal24h.add(Calendar.DAY_OF_YEAR, -1);
                cal24h.set(Calendar.HOUR_OF_DAY, 10);
                cal24h.set(Calendar.MINUTE, 0);
                cal24h.set(Calendar.SECOND, 0);

                if (cal24h.getTimeInMillis() > System.currentTimeMillis()) {
                    Intent intent24h = new Intent(context, NotificationReceiver.class);
                    intent24h.putExtra("titulo", "¡Tarea para mañana!");
                    intent24h.putExtra("mensaje", tituloTarea + " vence mañana.");
                    intent24h.putExtra("id", idTarea * 100);

                    PendingIntent pending24h = PendingIntent.getBroadcast(
                            context, idTarea * 100, intent24h,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );
                    alarmManager.set(AlarmManager.RTC_WAKEUP, cal24h.getTimeInMillis(), pending24h);
                }

                Calendar cal1h = Calendar.getInstance();
                cal1h.setTime(date);
                cal1h.set(Calendar.HOUR_OF_DAY, 19);
                cal1h.set(Calendar.MINUTE, 0);
                cal1h.set(Calendar.SECOND, 0);

                if (cal1h.getTimeInMillis() > System.currentTimeMillis()) {
                    Intent intent1h = new Intent(context, NotificationReceiver.class);
                    intent1h.putExtra("titulo", "¡Se acaba el tiempo!");
                    intent1h.putExtra("mensaje", "Se acaba pronto el día para realizar la tarea: " + tituloTarea);
                    intent1h.putExtra("id", (idTarea * 100) + 1);

                    PendingIntent pending1h = PendingIntent.getBroadcast(
                            context, (idTarea * 100) + 1, intent1h,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );
                    alarmManager.set(AlarmManager.RTC_WAKEUP, cal1h.getTimeInMillis(), pending1h);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}