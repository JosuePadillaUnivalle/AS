package com.example.as;

import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * MainActivity del juego de burbujas
 * Demuestra la integración de todos los conceptos de concurrencia
 */
public class MainActivity extends AppCompatActivity implements BubbleGameManager.GameEventListener {
    
    // Referencias a los elementos de la UI
    private FrameLayout startScreen;
    private LinearLayout gameScreen;
    private AnimatedBackgroundView animatedBackground;
    private BubbleGameView bubbleGameView;
    private TextView scoreText;
    private TextView timerText;
    private TextView statusText;
    private TextView userStatusText;
    private Button playButton;
    private Button leaderboardButton;
    private Button logoutButton;
    private Button logoutGameButton;
    private Button pauseButton;
    private Button restartButton;
    
    // Gestor del juego
    private BubbleGameManager gameManager;
    
    // Gestor de puntuaciones
    private ScoreManager scoreManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Configurar insets para pantalla completa
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Verificar si hay usuario logueado
        scoreManager = new ScoreManager(this);
        if (scoreManager.getCurrentUser() == null) {
            goToLogin();
            return;
        }
        
        // Inicializar componentes
        initializeViews();
        setupGameManager();
        setupButtons();
        updateUserStatus();
    }
    
    /**
     * Inicializa las referencias a los elementos de la UI
     */
    private void initializeViews() {
        startScreen = findViewById(R.id.startScreen);
        gameScreen = findViewById(R.id.gameScreen);
        animatedBackground = findViewById(R.id.animatedBackground);
        bubbleGameView = findViewById(R.id.bubbleGameView);
        scoreText = findViewById(R.id.scoreText);
        timerText = findViewById(R.id.timerText);
        statusText = findViewById(R.id.statusText);
        userStatusText = findViewById(R.id.userStatusText);
        playButton = findViewById(R.id.playButton);
        leaderboardButton = findViewById(R.id.leaderboardButton);
        logoutButton = findViewById(R.id.logoutButton);
        logoutGameButton = findViewById(R.id.logoutGameButton);
        pauseButton = findViewById(R.id.pauseButton);
        restartButton = findViewById(R.id.restartButton);
    }
    
    /**
     * Configura el gestor del juego
     */
    private void setupGameManager() {
        gameManager = new BubbleGameManager(bubbleGameView, this);
    }
    
    /**
     * Configura los listeners de los botones
     */
    private void setupButtons() {
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGame();
            }
        });
        
        leaderboardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToLeaderboard();
            }
        });
        
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });
        
        pauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pauseResumeGame();
            }
        });
        
        restartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartGame();
            }
        });
        
        logoutGameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });
    }
    
    /**
     * Inicia el juego
     */
    private void startGame() {
        // Cambiar a la pantalla del juego
        startScreen.setVisibility(View.GONE);
        gameScreen.setVisibility(View.VISIBLE);
        
        // Iniciar el juego
        gameManager.startGame();
    }
    
    /**
     * Reinicia el juego
     */
    private void restartGame() {
        gameManager.resetGame();
        gameManager.startGame();
    }
    
    /**
     * Va a la pantalla de login
     */
    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    /**
     * Va a la tabla de clasificación
     */
    private void goToLeaderboard() {
        Intent intent = new Intent(this, LeaderboardActivity.class);
        startActivity(intent);
    }
    
    /**
     * Cierra sesión del usuario
     */
    private void logoutUser() {
        if (scoreManager != null) {
            scoreManager.logout();
        }
        
        // Ir a la pantalla de login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    /**
     * Actualiza el estado del usuario en la pantalla
     */
    private void updateUserStatus() {
        if (userStatusText != null && scoreManager != null) {
            String currentUser = scoreManager.getCurrentUser();
            if (currentUser != null) {
                if (scoreManager.isGuestUser()) {
                    userStatusText.setText("👤 Modo Invitado - Las puntuaciones no se guardan");
                    userStatusText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                } else {
                    int maxScore = scoreManager.getCurrentUserMaxScore();
                    userStatusText.setText("👤 Usuario: " + currentUser + " | Mejor: " + maxScore + " puntos");
                    userStatusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                }
            }
        }
    }
    
    /**
     * Regresa a la pantalla de inicio
     */
    private void goToStartScreen() {
        // Asegurar que el juego esté completamente detenido
        if (gameManager != null) {
            gameManager.stopGame();
        }
        
        // Cambiar a la pantalla de inicio
        gameScreen.setVisibility(View.GONE);
        startScreen.setVisibility(View.VISIBLE);
        
        // Limpiar la vista del juego
        if (bubbleGameView != null) {
            bubbleGameView.clearBubbles();
        }
        
        // Actualizar el estado del usuario para mostrar la puntuación actualizada
        updateUserStatus();
    }
    
    /**
     * Pausa o reanuda el juego
     */
    private void pauseResumeGame() {
        gameManager.pauseResumeGame();
        
        if (gameManager.getGameState() == BubbleGameManager.GameState.PAUSED) {
            pauseButton.setText("Reanudar");
        } else if (gameManager.getGameState() == BubbleGameManager.GameState.PLAYING) {
            pauseButton.setText("Pausar");
        }
    }
    
    // Implementación de la interfaz GameEventListener
    
    // Callback para cambios de puntuación - actualiza UI desde background thread
    @Override
    public void onScoreChanged(int score) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                scoreText.setText("💎 PUNTUACIÓN: " + score);
                
                // Cambiar color según la puntuación
                if (score < 0) {
                    scoreText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                } else if (score > 100) {
                    scoreText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    scoreText.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
                }
            }
        });
    }
    
    // Callback para cambios de tiempo - actualiza UI desde background thread
    @Override
    public void onTimeChanged(int timeLeft) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                timerText.setText("Tiempo: " + timeLeft);
                
                // Cambiar color cuando queda poco tiempo
                if (timeLeft <= 10) {
                    timerText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                } else if (timeLeft <= 20) {
                    timerText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
                } else {
                    timerText.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
                }
            }
        });
    }
    
    // Callback para cambios de estado - actualiza UI desde background thread
    @Override
    public void onStatusChanged(String status) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                statusText.setText(status);
            }
        });
    }
    
    // Callback para cuando termina el juego - actualiza UI desde background thread
    @Override
    public void onGameEnded(int finalScore) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                // Actualizar puntuación máxima del usuario (solo si no es invitado)
                if (scoreManager != null) {
                    scoreManager.updateScore(finalScore);
                }
                
                // Obtener información del usuario
                boolean isGuest = scoreManager != null && scoreManager.isGuestUser();
                int maxScore = scoreManager != null ? scoreManager.getCurrentUserMaxScore() : 0;
                
                String maxScoreText;
                if (isGuest) {
                    maxScoreText = " (Modo invitado - no se guarda)";
                } else if (maxScore > finalScore) {
                    maxScoreText = String.format(" (Mejor: %d)", maxScore);
                } else {
                    maxScoreText = " ¡NUEVO RÉCORD!";
                }
                
                // Mostrar estadísticas finales
                String stats = String.format(
                    "¡Juego terminado!\n" +
                    "Puntuación final: %d%s\n" +
                    "Burbujas buenas: %d\n" +
                    "Burbujas trampa: %d\n" +
                    "Burbujas especiales: %d",
                    finalScore, maxScoreText,
                    gameManager.getGoodBubbles(),
                    gameManager.getTrapBubbles(),
                    gameManager.getSpecialBubbles()
                );
                
                statusText.setText(stats);
                
                // Actualizar el estado del usuario para mostrar la nueva puntuación
                updateUserStatus();
                
                // Mostrar botón para volver al inicio después de 5 segundos
                new android.os.Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        // Verificar que el juego realmente terminó antes de cambiar de pantalla
                        if (gameManager.getGameState() == BubbleGameManager.GameState.ENDED) {
                            goToStartScreen();
                        }
                    }
                }, 5000);
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Limpiar recursos del juego
        if (gameManager != null) {
            gameManager.cleanup();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Iniciar animación del fondo cuando la app se reanuda
        if (animatedBackground != null) {
            animatedBackground.updateBubbles();
        }
        // Actualizar estado del usuario
        updateUserStatus();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Pausar el juego cuando la app se pausa
        if (gameManager != null && gameManager.getGameState() == BubbleGameManager.GameState.PLAYING) {
            gameManager.pauseResumeGame();
        }
    }
}