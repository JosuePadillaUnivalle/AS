package com.example.as;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/**
 * Activity de Tabla de Clasificación
 * Demuestra el uso de datos persistentes y ranking
 */
public class LeaderboardActivity extends AppCompatActivity {
    
    private TextView currentUserText;
    private TextView currentRankText;
    private LinearLayout leaderboardContainer;
    private Button backButton;
    private Button playButton;
    private Button logoutButton;
    private AnimatedBackgroundView animatedBackground;
    
    private ScoreManager scoreManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);
        
        // Inicializar componentes
        initializeViews();
        setupScoreManager();
        setupButtons();
        loadLeaderboard();
        
        // Iniciar animación del fondo
        if (animatedBackground != null) {
            animatedBackground.updateBubbles();
        }
    }
    
    /**
     * Inicializa las referencias a los elementos de la UI
     */
    private void initializeViews() {
        currentUserText = findViewById(R.id.currentUserText);
        currentRankText = findViewById(R.id.currentRankText);
        leaderboardContainer = findViewById(R.id.leaderboardContainer);
        backButton = findViewById(R.id.backButton);
        playButton = findViewById(R.id.playButton);
        logoutButton = findViewById(R.id.logoutButton);
        animatedBackground = findViewById(R.id.animatedBackground);
    }
    
    /**
     * Configura el gestor de puntuaciones
     */
    private void setupScoreManager() {
        scoreManager = new ScoreManager(this);
    }
    
    /**
     * Configura los listeners de los botones
     */
    private void setupButtons() {
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToMainActivity();
            }
        });
        
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }
    
    /**
     * Carga la tabla de clasificación
     */
    private void loadLeaderboard() {
        // Limpiar contenedor
        leaderboardContainer.removeAllViews();
        
        // Obtener datos del usuario actual
        String currentUser = scoreManager.getCurrentUser();
        
        // Mostrar información del usuario actual
        if (currentUser != null) {
            if (scoreManager.isGuestUser()) {
                currentUserText.setText("👤 Modo Invitado");
                currentRankText.setText("⚠️ Las puntuaciones no se guardan en este modo");
            } else {
                int currentRank = scoreManager.getCurrentUserRank();
                int currentMaxScore = scoreManager.getCurrentUserMaxScore();
                currentUserText.setText("👤 Usuario: " + currentUser);
                currentRankText.setText("🏆 Posición: #" + currentRank + " | Mejor: " + currentMaxScore + " puntos");
            }
        } else {
            currentUserText.setText("❌ No hay usuario logueado");
            currentRankText.setText("");
        }
        
        // Obtener tabla de clasificación
        List<UserScore> leaderboard = scoreManager.getLeaderboard();
        
        if (leaderboard.isEmpty()) {
            // Mostrar mensaje si no hay datos
            TextView noDataText = new TextView(this);
            noDataText.setText("📊 No hay puntuaciones registradas aún");
            noDataText.setTextSize(18);
            noDataText.setTextColor(0xFFFFFFFF);
            noDataText.setGravity(android.view.Gravity.CENTER);
            noDataText.setPadding(32, 64, 32, 64);
            noDataText.setShadowLayer(2, 1, 1, 0x80000000);
            leaderboardContainer.addView(noDataText);
            return;
        }
        
        // Crear elementos de la tabla
        for (int i = 0; i < leaderboard.size(); i++) {
            UserScore score = leaderboard.get(i);
            View rankItem = createRankItem(i + 1, score, currentUser);
            leaderboardContainer.addView(rankItem);
        }
    }
    
    /**
     * Crea un elemento de la tabla de clasificación
     */
    private View createRankItem(int position, UserScore score, String currentUser) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View itemView = inflater.inflate(android.R.layout.simple_list_item_2, leaderboardContainer, false);
        
        // Configurar el layout
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 8, 0, 8);
        itemView.setLayoutParams(params);
        
        // Configurar colores según la posición
        int backgroundColor;
        int textColor = 0xFFFFFFFF;
        
        if (position == 1) {
            backgroundColor = 0x80FFD700; // Dorado para el 1er lugar
        } else if (position == 2) {
            backgroundColor = 0x80C0C0C0; // Plateado para el 2do lugar
        } else if (position == 3) {
            backgroundColor = 0x80CD7F32; // Bronce para el 3er lugar
        } else if (score.getUsername().equals(currentUser)) {
            backgroundColor = 0x804CAF50; // Verde para el usuario actual
        } else {
            backgroundColor = 0x80000000; // Negro transparente para otros
        }
        
        itemView.setBackgroundColor(backgroundColor);
        
        // Configurar textos
        TextView text1 = itemView.findViewById(android.R.id.text1);
        TextView text2 = itemView.findViewById(android.R.id.text2);
        
        // Emoji según la posición
        String positionEmoji;
        if (position == 1) {
            positionEmoji = "🥇";
        } else if (position == 2) {
            positionEmoji = "🥈";
        } else if (position == 3) {
            positionEmoji = "🥉";
        } else {
            positionEmoji = "🏅";
        }
        
        text1.setText(positionEmoji + " #" + position + " - " + score.getUsername());
        text1.setTextSize(18);
        text1.setTextColor(textColor);
        text1.setShadowLayer(2, 1, 1, 0x80000000);
        
        text2.setText("💎 " + score.getMaxScore() + " puntos");
        text2.setTextSize(16);
        text2.setTextColor(textColor);
        text2.setShadowLayer(2, 1, 1, 0x80000000);
        
        return itemView;
    }
    
    /**
     * Va a la actividad principal
     */
    private void goToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    
    /**
     * Cierra sesión
     */
    private void logout() {
        scoreManager.logout();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos cuando se reanuda la actividad
        loadLeaderboard();
        
        // Iniciar animación del fondo
        if (animatedBackground != null) {
            animatedBackground.updateBubbles();
        }
    }
}
