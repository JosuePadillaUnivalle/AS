package com.example.as;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

/**
 * Servicio de notificaciones programadas para el juego de burbujas
 * Extiende JobService para manejar notificaciones automáticas
 */
public class NotificationJobService extends JobService {
    
    // Constantes para notificaciones
    private static final String CHANNEL_ID = "bubble_game_notifications";
    private static final String CHANNEL_NAME = "Bubble Game Notifications";
    private static final int NOTIFICATION_ID = 1;
    
    @Override
    public boolean onStartJob(JobParameters params) {
        android.util.Log.d("NotificationJobService", "onStartJob llamado");
        
        // Crear canal de notificaciones si es necesario
        createNotificationChannel();
        
        // Mostrar notificación
        showGameNotification();
        
        // El trabajo se completó exitosamente
        return false; // No necesitamos que el sistema reprograme el trabajo
    }
    
    @Override
    public boolean onStopJob(JobParameters params) {
        // No necesitamos hacer nada especial al detener el trabajo
        return false;
    }
    
    /**
     * Crea el canal de notificaciones para Android 8.0+
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Notificaciones del juego de burbujas");
            channel.enableLights(true);
            channel.enableVibration(true);
            
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    
    /**
     * Muestra la notificación del juego
     */
    private void showGameNotification() {
        // Intent para abrir la aplicación cuando se toque la notificación
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        // Crear la notificación
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("¡Bubble Game!")
            .setContentText("¡Llevas 2 minutos jugando! ¿Quieres continuar?")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setOngoing(false);
        
        // Mostrar la notificación
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
            android.util.Log.d("NotificationJobService", "Notificación mostrada");
        } else {
            android.util.Log.e("NotificationJobService", "NotificationManager es null");
        }
    }
}
