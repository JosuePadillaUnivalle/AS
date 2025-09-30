package com.example.as;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

// Gestor principal del juego - maneja toda la lógica de concurrencia
public class BubbleGameManager {
    
    // Interfaces para comunicación con la UI
    public interface GameEventListener {
        void onScoreChanged(int score);
        void onTimeChanged(int timeLeft);
        void onStatusChanged(String status);
        void onGameEnded(int finalScore);
    }
    
    // Estados del juego
    public enum GameState {
        WAITING,    // Esperando a comenzar
        PLAYING,    // Juego en curso
        PAUSED,     // Juego pausado
        ENDED       // Juego terminado
    }
    
    private BubbleGameView gameView;
    private GameEventListener listener;
    private GameState gameState;
    private Context context;
    
    // JobScheduler para notificaciones
    private JobScheduler jobScheduler;
    private static final int JOB_ID = 1001;
    
    // Variables del juego
    private int score;
    private int timeLeft;
    private int goodBubbles;
    private int trapBubbles;
    private int specialBubbles;
    
    // Executors para manejar diferentes tipos de tareas
    private ExecutorService bubbleExecutor;           // Pool para burbujas
    private ScheduledExecutorService gameExecutor;    // Pool para tareas del juego
    private ScheduledExecutorService bubbleGenerator; // Pool para generar burbujas
    
    // Handler para comunicación con UI thread
    private Handler uiHandler;
    
    // Runnable principal de actualización del juego
    private Runnable gameUpdateRunnable;
    
    // Control de generación de burbujas
    private Random random;
    private boolean isGeneratingBubbles;
    
    // Control de tareas programadas
    // Futures para controlar tareas programadas
    private java.util.concurrent.ScheduledFuture<?> gameUpdateTask;
    private java.util.concurrent.ScheduledFuture<?> bubbleGenerationTask;
    private java.util.concurrent.ScheduledFuture<?> timerTask;
    
    public BubbleGameManager(BubbleGameView gameView, GameEventListener listener, Context context) {
        this.gameView = gameView;
        this.listener = listener;
        this.context = context;
        this.gameState = GameState.WAITING;
        this.random = new Random();
        
        // Inicializar JobScheduler
        this.jobScheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        
        // Inicializar executors para diferentes tareas
        this.bubbleExecutor = Executors.newFixedThreadPool(10); // Pool para burbujas
        this.gameExecutor = Executors.newScheduledThreadPool(2); // Pool para tareas del juego
        this.bubbleGenerator = Executors.newScheduledThreadPool(1); // Pool para generar burbujas
        
        // Handler para comunicación con UI thread
        this.uiHandler = new Handler(Looper.getMainLooper());
        
        // Configurar el listener de toques
        setupTouchListener();
        
        // Configurar el runnable de actualización del juego
        setupGameUpdateRunnable();
    }
    
    /**
     * Programa las notificaciones cada 2 minutos usando JobScheduler
     */
    private void scheduleNotifications() {
        if (jobScheduler != null) {
            // Cancelar trabajos existentes primero
            jobScheduler.cancel(JOB_ID);
            
            // Crear JobInfo para notificaciones periódicas
            JobInfo jobInfo = new JobInfo.Builder(JOB_ID, new ComponentName(context, NotificationJobService.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_NONE)
                .setPersisted(true)
                .setPeriodic(2 * 60 * 1000) // 2 minutos
                .build();
            
            // Programar el trabajo
            int result = jobScheduler.schedule(jobInfo);
            
            if (result == JobScheduler.RESULT_SUCCESS) {
                android.util.Log.d("BubbleGame", "JobScheduler programado para 2 minutos");
            } else {
                android.util.Log.e("BubbleGame", "Error al programar JobScheduler");
            }
        }
    }
    
    /**
     * Configura el listener de toques de burbujas
     */
    private void setupTouchListener() {
        gameView.setOnBubbleTouchedListener(new BubbleGameView.OnBubbleTouchedListener() {
            @Override
            public void onBubbleTouched(Bubble bubble) {
                if (gameState == GameState.PLAYING) {
                    // Usar Callable para calcular el impacto del toque
                    processBubbleTouch(bubble);
                }
            }
        });
    }
    
    // Configura el runnable principal que actualiza el juego continuamente
    private void setupGameUpdateRunnable() {
        gameUpdateRunnable = new Runnable() {
            @Override
            public void run() {
                if (gameState == GameState.PLAYING) {
                    // Actualizar UI desde background thread usando handler
                    uiHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            gameView.updateBubbles();
                            gameView.invalidate(); // Redibujar
                        }
                    });
                    
                    // Programar siguiente actualización cada 30ms
                    gameExecutor.schedule(this, 30, TimeUnit.MILLISECONDS);
                }
            }
        };
    }
    
    // Procesa toque de burbuja usando Callable y Future para cálculos complejos
    private void processBubbleTouch(Bubble bubble) {
        // Callable para calcular resultado del toque en background thread
        Callable<TouchResult> touchCallable = new Callable<TouchResult>() {
            @Override
            public TouchResult call() throws Exception {
                Thread.sleep(10); // Simular procesamiento
                
                TouchResult result = new TouchResult();
                result.bubble = bubble;
                result.points = bubble.getPoints();
                result.bubbleType = bubble.getType();
                
                // Calcular efectos especiales
                if (bubble.getType() == Bubble.BubbleType.SPECIAL) {
                    result.bonusMultiplier = 1.5f;
                    result.points = (int)(result.points * result.bonusMultiplier);
                }
                
                return result;
            }
        };
        
        // Ejecutar Callable y obtener Future
        Future<TouchResult> future = bubbleExecutor.submit(touchCallable);
        
        // Procesar resultado cuando esté listo
        bubbleExecutor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    TouchResult result = future.get(); // Esperar resultado
                    
                    // Actualizar UI desde background thread
                    uiHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            handleTouchResult(result);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
    
    /**
     * Maneja el resultado del toque de una burbuja
     */
    private void handleTouchResult(TouchResult result) {
        // Explotar la burbuja
        result.bubble.explode();
        
        // Actualizar puntuación
        score += result.points;
        
        // Actualizar contadores
        switch (result.bubbleType) {
            case GOOD:
                goodBubbles++;
                break;
            case TRAP:
                trapBubbles++;
                break;
            case SPECIAL:
                specialBubbles++;
                break;
        }
        
        // Notificar cambios
        if (listener != null) {
            listener.onScoreChanged(score);
            
            String status = "¡" + (result.points > 0 ? "+" : "") + result.points + " puntos!";
            if (result.bonusMultiplier > 1.0f) {
                status += " ¡BONUS!";
            }
            listener.onStatusChanged(status);
        }
    }
    
    /**
     * Inicia el juego
     */
    public void startGame() {
        if (gameState == GameState.WAITING || gameState == GameState.ENDED) {
            resetGame();
            gameState = GameState.PLAYING;
            
            // Iniciar generación de burbujas
            startBubbleGeneration();
            
            // Iniciar temporizador
            startTimer();
            
            // Iniciar actualización del juego
            gameUpdateTask = gameExecutor.schedule(gameUpdateRunnable, 0, TimeUnit.MILLISECONDS);
            
            // Programar notificaciones
            scheduleNotifications();
            
            if (listener != null) {
                listener.onStatusChanged("¡Juego iniciado! ¡Reflejos rápidos! Toca verdes y amarillas, evita las rojas!");
            }
        }
    }
    
    /**
     * Pausa/reanuda el juego
     */
    public void pauseResumeGame() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
            
            // Cancelar tareas de actualización
            if (gameUpdateTask != null) {
                gameUpdateTask.cancel(false);
            }
            if (bubbleGenerationTask != null) {
                bubbleGenerationTask.cancel(false);
            }
            
            stopBubbleGeneration();
            
            // Enviar broadcast de pausa
            sendGamePausedBroadcast();
            
            if (listener != null) {
                listener.onStatusChanged("Juego pausado");
            }
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
            startBubbleGeneration();
            gameUpdateTask = gameExecutor.schedule(gameUpdateRunnable, 0, TimeUnit.MILLISECONDS);
            if (listener != null) {
                listener.onStatusChanged("Juego reanudado");
            }
        }
    }
    
    /**
     * Detiene el juego
     */
    public void stopGame() {
        gameState = GameState.ENDED;
        
        // Cancelar todas las tareas programadas
        if (gameUpdateTask != null) {
            gameUpdateTask.cancel(false);
        }
        if (bubbleGenerationTask != null) {
            bubbleGenerationTask.cancel(false);
        }
        if (timerTask != null) {
            timerTask.cancel(false);
        }
        
        stopBubbleGeneration();
        
        // Cancelar JobScheduler
        if (jobScheduler != null) {
            jobScheduler.cancel(JOB_ID);
            android.util.Log.d("BubbleGame", "JobScheduler cancelado");
        }
        
        // Enviar broadcast de fin de juego
        sendGameEndedBroadcast(score);
        
        if (listener != null) {
            listener.onGameEnded(score);
            listener.onStatusChanged("Juego terminado! Puntuación final: " + score);
        }
    }
    
    /**
     * Reinicia el juego
     */
    public void resetGame() {
        score = 0;
        timeLeft = 30;
        goodBubbles = 0;
        trapBubbles = 0;
        specialBubbles = 0;
        
        gameView.clearBubbles();
        
        if (listener != null) {
            listener.onScoreChanged(score);
            listener.onTimeChanged(timeLeft);
            listener.onStatusChanged("¡Toca para comenzar!");
        }
    }
    
    // Inicia generación automática de burbujas usando ScheduledExecutor
    private void startBubbleGeneration() {
        isGeneratingBubbles = true;
        
        // Programar generación de burbujas cada 400ms
        bubbleGenerationTask = bubbleGenerator.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                if (isGeneratingBubbles && gameState == GameState.PLAYING) {
                    generateRandomBubble();
                }
            }
        }, 0, 400, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Detiene la generación de burbujas
     */
    private void stopBubbleGeneration() {
        isGeneratingBubbles = false;
    }
    
    /**
     * Genera una burbuja aleatoria
     */
    private void generateRandomBubble() {
        // Generar posición aleatoria en la parte inferior
        float x = random.nextFloat() * gameView.getWidth();
        float y = gameView.getHeight() + 50;
        
        // Determinar tipo de burbuja (probabilidades para reflejos de adulto)
        Bubble.BubbleType type;
        float rand = random.nextFloat();
        if (rand < 0.4f) {
            type = Bubble.BubbleType.GOOD;      // 40% burbujas buenas
        } else if (rand < 0.75f) {
            type = Bubble.BubbleType.TRAP;      // 35% burbujas trampa (más obstáculos)
        } else {
            type = Bubble.BubbleType.SPECIAL;   // 25% burbujas especiales (más desafío)
        }
        
        // Crear nueva burbuja
        Bubble newBubble = new Bubble(x, y, type);
        
        // Agregar a la vista (thread-safe)
        uiHandler.post(new Runnable() {
            @Override
            public void run() {
                gameView.addBubble(newBubble);
            }
        });
    }
    
    // Inicia timer del juego usando ScheduledExecutor
    private void startTimer() {
        // Programar actualización del timer cada segundo
        timerTask = gameExecutor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                if (gameState == GameState.PLAYING) {
                    timeLeft--;
                    
                    // Actualizar UI desde background thread
                    uiHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (listener != null) {
                                listener.onTimeChanged(timeLeft);
                            }
                        }
                    });
                    
                    if (timeLeft <= 0) {
                        stopGame();
                    }
                }
            }
        }, 1, 1, TimeUnit.SECONDS);
    }
    
    /**
     * Envía broadcast cuando el juego se pausa
     */
    private void sendGamePausedBroadcast() {
        if (context != null) {
            Intent intent = new Intent(GameBroadcastReceiver.ACTION_GAME_PAUSED);
            context.sendBroadcast(intent);
            android.util.Log.d("BubbleGame", "Broadcast GAME_PAUSED enviado");
        } else {
            android.util.Log.e("BubbleGame", "Context es null, no se puede enviar broadcast");
        }
    }
    
    /**
     * Envía broadcast cuando el juego termina
     */
    private void sendGameEndedBroadcast(int finalScore) {
        if (context != null) {
            Intent intent = new Intent(GameBroadcastReceiver.ACTION_GAME_ENDED);
            intent.putExtra(GameBroadcastReceiver.EXTRA_SCORE, finalScore);
            context.sendBroadcast(intent);
        }
    }
    
    
    /**
     * Libera recursos
     */
    public void cleanup() {
        if (bubbleExecutor != null && !bubbleExecutor.isShutdown()) {
            bubbleExecutor.shutdown();
        }
        if (gameExecutor != null && !gameExecutor.isShutdown()) {
            gameExecutor.shutdown();
        }
        if (bubbleGenerator != null && !bubbleGenerator.isShutdown()) {
            bubbleGenerator.shutdown();
        }
    }
    
    // Getters
    public GameState getGameState() { return gameState; }
    public int getScore() { return score; }
    public int getTimeLeft() { return timeLeft; }
    public int getGoodBubbles() { return goodBubbles; }
    public int getTrapBubbles() { return trapBubbles; }
    public int getSpecialBubbles() { return specialBubbles; }
    
    /**
     * Clase para almacenar el resultado de un toque
     */
    private static class TouchResult {
        Bubble bubble;
        int points;
        Bubble.BubbleType bubbleType;
        float bonusMultiplier = 1.0f;
    }
}
