package com.example.as;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity de Login y Registro
 * Demuestra el uso de SharedPreferences para persistencia de datos
 */
public class LoginActivity extends AppCompatActivity {
    
    private EditText usernameEditText;
    private Button loginButton;
    private Button registerButton;
    private Button guestButton;
    private TextView statusText;
    private AnimatedBackgroundView animatedBackground;
    
    private ScoreManager scoreManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        // Inicializar componentes
        initializeViews();
        setupScoreManager();
        setupButtons();
        
        // Iniciar animación del fondo
        if (animatedBackground != null) {
            animatedBackground.updateBubbles();
        }
    }
    
    /**
     * Inicializa las referencias a los elementos de la UI
     */
    private void initializeViews() {
        usernameEditText = findViewById(R.id.usernameEditText);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        guestButton = findViewById(R.id.guestButton);
        statusText = findViewById(R.id.statusText);
        animatedBackground = findViewById(R.id.animatedBackground);
    }
    
    /**
     * Configura el gestor de puntuaciones
     */
    private void setupScoreManager() {
        scoreManager = new ScoreManager(this);
        
        // Si ya hay un usuario logueado, ir directamente al juego
        if (scoreManager.getCurrentUser() != null) {
            goToMainActivity();
        }
    }
    
    /**
     * Configura los listeners de los botones
     */
    private void setupButtons() {
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
        
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptRegister();
            }
        });
        
        guestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginAsGuest();
            }
        });
    }
    
    /**
     * Intenta iniciar sesión
     */
    private void attemptLogin() {
        String username = usernameEditText.getText().toString().trim();
        
        if (username.isEmpty()) {
            showStatus("⚠️ Por favor ingresa tu nombre de usuario", true);
            return;
        }
        
        if (scoreManager.loginUser(username)) {
            showStatus("✅ ¡Bienvenido " + username + "!", false);
            
            // Delay para transición suave usando Handler
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    goToMainActivity();
                }
            }, 1500);
        } else {
            showStatus("❌ Usuario no encontrado. ¿Quieres crear uno nuevo?", true);
        }
    }
    
    /**
     * Intenta registrar un nuevo usuario
     */
    private void attemptRegister() {
        String username = usernameEditText.getText().toString().trim();
        
        if (username.isEmpty()) {
            showStatus("⚠️ Por favor ingresa un nombre de usuario", true);
            return;
        }
        
        if (username.length() < 3) {
            showStatus("⚠️ El nombre de usuario debe tener al menos 3 caracteres", true);
            return;
        }
        
        if (scoreManager.userExists(username)) {
            // Mostrar diálogo de confirmación para usuario duplicado
            showDuplicateUserDialog(username);
        } else {
            // Registrar usuario nuevo
            registerNewUser(username);
        }
    }
    
    /**
     * Inicia sesión como invitado
     */
    private void loginAsGuest() {
        scoreManager.loginAsGuest();
        showStatus("👤 ¡Jugando como invitado! Las puntuaciones no se guardarán", false);
        
        // Ir al juego después de un breve delay
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                goToMainActivity();
            }
        }, 1500);
    }
    
    /**
     * Muestra un mensaje de estado
     */
    private void showStatus(String message, boolean isError) {
        statusText.setText(message);
        statusText.setVisibility(View.VISIBLE);
        
        if (isError) {
            statusText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
        } else {
            statusText.setTextColor(getResources().getColor(android.R.color.holo_green_light));
        }
        
        // Ocultar mensaje después de 5 segundos usando Handler
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                statusText.setVisibility(View.GONE);
            }
        }, 5000);
    }
    
    /**
     * Muestra diálogo de confirmación para usuario duplicado
     */
    private void showDuplicateUserDialog(String username) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("⚠️ Usuario Existente");
        builder.setMessage("El usuario '" + username + "' ya existe.\n\n¿Quieres continuar con este usuario?");
        
        builder.setPositiveButton("✅ SÍ, CONTINUAR", (dialog, which) -> {
            // Iniciar sesión con el usuario existente
            scoreManager.loginUser(username);
            showStatus("✅ ¡Bienvenido " + username + "!", false);
            goToMainActivity();
        });
        
        builder.setNegativeButton("❌ CANCELAR", (dialog, which) -> {
            showStatus("❌ Registro cancelado", true);
        });
        
        builder.setNeutralButton("🔄 USAR OTRO NOMBRE", (dialog, which) -> {
            String suggestedUsername = scoreManager.suggestUniqueUsername(username);
            usernameEditText.setText(suggestedUsername);
            showStatus("💡 Sugerencia: " + suggestedUsername, false);
        });
        
        builder.show();
    }
    
    /**
     * Registra un nuevo usuario
     */
    private void registerNewUser(String username) {
        if (scoreManager.registerUser(username)) {
            showStatus("✅ ¡Usuario registrado exitosamente! Iniciando sesión...", false);
            
            // Iniciar sesión automáticamente
            scoreManager.loginUser(username);
            
            // Ir al juego después de un breve delay
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    goToMainActivity();
                }
            }, 2000);
        } else {
            showStatus("❌ Error al registrar usuario", true);
        }
    }
    
    /**
     * Va a la actividad principal
     */
    private void goToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Iniciar animación del fondo cuando la app se reanuda
        if (animatedBackground != null) {
            animatedBackground.updateBubbles();
        }
    }
}
