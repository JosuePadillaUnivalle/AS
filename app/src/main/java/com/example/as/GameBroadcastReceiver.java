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
 * Receptor de broadcasts para eventos del juego de burbujas
 * Escucha eventos de pausa y fin de juego para mostrar notificaciones
 */
public class GameBroadcastReceiver extends BroadcastReceiver {
    
    // Constantes para notificaciones
    private static final String CHANNEL_ID = "bubble_game_notifications";
    private static final String CHANNEL_NAME = "Bubble Game Notifications";
    private static final int NOTIFICATION_ID = 2;
    
    // Constantes para acciones de broadcast
    public static final String ACTION_GAME_PAUSED = "com.example.as.GAME_PAUSED";
    public static final String ACTION_GAME_ENDED = "com.example.as.GAME_ENDED";
    
    // Claves para extras
    public static final String EXTRA_SCORE = "score";
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        android.util.Log.d("GameBroadcastReceiver", "onReceive llamado con acción: " + action);
        
        if (action != null) {
            // Crear canal de notificaciones si es necesario
            createNotificationChannel(context);
            
            switch (action) {
                case ACTION_GAME_PAUSED:
                    android.util.Log.d("GameBroadcastReceiver", "Mostrando notificación de pausa");
                    showPauseNotification(context);
                    break;
                case ACTION_GAME_ENDED:
                    int score = intent.getIntExtra(EXTRA_SCORE, 0);
                    android.util.Log.d("GameBroadcastReceiver", "Mostrando notificación de fin con puntuación: " + score);
                    showGameEndNotification(context, score);
                    break;
            }
        }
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
     * Muestra notificación cuando el juego se pausa
     */
    private void showPauseNotification(Context context) {
        // Intent para abrir la aplicación cuando se toque la notificación
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        // Crear la notificación de pausa
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_pause)
            .setContentTitle("¡Juego pausado!")
            .setContentText("¡Juego pausado! Presiona 'Reanudar' para continuar")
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
            android.util.Log.d("GameBroadcastReceiver", "Notificación de pausa mostrada");
        } else {
            android.util.Log.e("GameBroadcastReceiver", "NotificationManager es null para pausa");
        }
    }
    
    /**
     * Muestra notificación cuando el juego termina
     */
    private void showGameEndNotification(Context context, int score) {
        // Intent para abrir la aplicación cuando se toque la notificación
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        // Crear la notificación de fin de juego
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("¡Partida terminada!")
            .setContentText("¡Partida terminada! Puntuación guardada: " + score + " puntos")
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
            android.util.Log.d("GameBroadcastReceiver", "Notificación de pausa mostrada");
        } else {
            android.util.Log.e("GameBroadcastReceiver", "NotificationManager es null para pausa");
        }
    }
}
