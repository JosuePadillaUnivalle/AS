package com.example.as;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

/**
 * Receptor de alarmas para notificaciones del juego de burbujas
 * Más confiable que JobScheduler para notificaciones periódicas
 */
public class AlarmReceiver extends BroadcastReceiver {
    
    // Constantes para notificaciones
    private static final String CHANNEL_ID = "bubble_game_notifications";
    private static final String CHANNEL_NAME = "Bubble Game Notifications";
    private static final int NOTIFICATION_ID = 1;
    
    @Override
    public void onReceive(Context context, Intent intent) {
        android.util.Log.d("AlarmReceiver", "Alarma recibida - mostrando notificación");
        
        // Crear canal de notificaciones si es necesario
        createNotificationChannel(context);
        
        // Mostrar notificación
        showGameNotification(context);
    }
    
    /**
     * Crea el canal de notificaciones para Android 8.0+
     */
    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notificaciones del juego de burbujas");
            channel.enableLights(true);
            channel.enableVibration(true);
            
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    
    /**
     * Muestra la notificación del juego
     */
    private void showGameNotification(Context context) {
        // Intent para abrir la aplicación cuando se toque la notificación
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        // Crear la notificación
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("¡Bubble Game!")
            .setContentText("¡Llevas 2 minutos jugando! ¿Quieres continuar?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOngoing(false)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(new long[]{0, 1000, 500, 1000});
        
        // Mostrar la notificación
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
            android.util.Log.d("AlarmReceiver", "Notificación mostrada exitosamente");
        } else {
            android.util.Log.e("AlarmReceiver", "NotificationManager es null");
        }
    }
}
