package com.example.as;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Vista personalizada para el fondo animado con burbujas flotantes
 * Demuestra el uso de animaciones personalizadas y efectos visuales
 */
public class AnimatedBackgroundView extends View {
    
    private List<FloatingBubble> floatingBubbles;
    private Paint backgroundPaint;
    private Paint bubblePaint;
    private Random random;
    private long lastUpdateTime;
    
    // Configuración de animación
    private static final int MAX_BUBBLES = 15;
    private static final int ANIMATION_SPEED = 16; // ms entre frames
    
    public AnimatedBackgroundView(Context context) {
        super(context);
        init();
    }
    
    public AnimatedBackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public AnimatedBackgroundView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        floatingBubbles = new ArrayList<>();
        random = new Random();
        lastUpdateTime = System.currentTimeMillis();
        
        // Configurar pintura de fondo con gradiente
        backgroundPaint = new Paint();
        
        // Configurar pintura de burbujas
        bubblePaint = new Paint();
        bubblePaint.setAntiAlias(true);
        
        // Crear burbujas iniciales
        createInitialBubbles();
    }
    
    /**
     * Crea las burbujas flotantes iniciales
     */
    private void createInitialBubbles() {
        for (int i = 0; i < MAX_BUBBLES; i++) {
            floatingBubbles.add(createRandomBubble());
        }
    }
    
    /**
     * Crea una burbuja flotante aleatoria
     */
    private FloatingBubble createRandomBubble() {
        FloatingBubble bubble = new FloatingBubble();
        bubble.x = random.nextFloat() * getWidth();
        bubble.y = getHeight() + random.nextFloat() * 200; // Empezar desde abajo
        bubble.radius = 20 + random.nextFloat() * 40; // Radio entre 20-60
        bubble.speed = 0.5f + random.nextFloat() * 1.5f; // Velocidad entre 0.5-2.0
        bubble.alpha = 50 + random.nextInt(100); // Transparencia entre 50-150
        bubble.color = getRandomBubbleColor();
        bubble.oscillation = random.nextFloat() * 0.02f; // Movimiento de lado a lado
        bubble.oscillationPhase = random.nextFloat() * (float) Math.PI * 2;
        return bubble;
    }
    
    /**
     * Obtiene un color aleatorio para la burbuja
     */
    private int getRandomBubbleColor() {
        int[] colors = {
            0xFF87CEEB, // Azul cielo
            0xFF98D8E8, // Azul claro
            0xFFB0E0E6, // Azul polvo
            0xFFE0F6FF, // Azul muy claro
            0xFFFFFFFF, // Blanco
            0xFFF0F8FF  // Azul alice
        };
        return colors[random.nextInt(colors.length)];
    }
    
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        
        // Recrear burbujas cuando cambie el tamaño
        floatingBubbles.clear();
        createInitialBubbles();
        
        // Configurar gradiente de fondo
        setupBackgroundGradient();
    }
    
    /**
     * Configura el gradiente de fondo
     */
    private void setupBackgroundGradient() {
        int[] colors = {0xFF1E3C72, 0xFF2A5298, 0xFF87CEEB, 0xFFB0E0E6};
        float[] positions = {0.0f, 0.3f, 0.7f, 1.0f};
        
        LinearGradient gradient = new LinearGradient(
            0, 0, 0, getHeight(),
            colors, positions,
            Shader.TileMode.CLAMP
        );
        backgroundPaint.setShader(gradient);
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        // Dibujar fondo con gradiente
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
        
        // Dibujar burbujas flotantes
        for (FloatingBubble bubble : floatingBubbles) {
            drawFloatingBubble(canvas, bubble);
        }
        
        // Programar siguiente frame
        postInvalidateDelayed(ANIMATION_SPEED);
    }
    
    /**
     * Dibuja una burbuja flotante individual
     */
    private void drawFloatingBubble(Canvas canvas, FloatingBubble bubble) {
        // Configurar pintura con transparencia
        bubblePaint.setColor(bubble.color);
        bubblePaint.setAlpha(bubble.alpha);
        
        // Dibujar burbuja principal
        canvas.drawCircle(bubble.x, bubble.y, bubble.radius, bubblePaint);
        
        // Dibujar borde brillante
        bubblePaint.setStyle(Paint.Style.STROKE);
        bubblePaint.setStrokeWidth(2);
        bubblePaint.setColor(0xFFFFFFFF);
        bubblePaint.setAlpha(Math.min(255, bubble.alpha + 50));
        canvas.drawCircle(bubble.x, bubble.y, bubble.radius, bubblePaint);
        
        // Dibujar brillo interno
        bubblePaint.setStyle(Paint.Style.FILL);
        bubblePaint.setColor(0xFFFFFFFF);
        bubblePaint.setAlpha(80);
        canvas.drawCircle(
            bubble.x - bubble.radius * 0.3f, 
            bubble.y - bubble.radius * 0.3f, 
            bubble.radius * 0.3f, 
            bubblePaint
        );
        
        // Restaurar estilo
        bubblePaint.setStyle(Paint.Style.FILL);
    }
    
    /**
     * Actualiza las posiciones de las burbujas
     */
    public void updateBubbles() {
        long currentTime = System.currentTimeMillis();
        float deltaTime = (currentTime - lastUpdateTime) / 1000.0f;
        lastUpdateTime = currentTime;
        
        for (FloatingBubble bubble : floatingBubbles) {
            // Mover hacia arriba
            bubble.y -= bubble.speed * deltaTime * 100;
            
            // Movimiento de lado a lado
            bubble.x += Math.sin(bubble.oscillationPhase) * bubble.oscillation * deltaTime * 100;
            bubble.oscillationPhase += deltaTime * 2;
            
            // Efecto de pulsación
            bubble.radius += Math.sin(bubble.oscillationPhase * 1.5f) * 0.5f;
            
            // Si la burbuja sale por arriba, recrearla abajo
            if (bubble.y < -bubble.radius) {
                bubble.y = getHeight() + bubble.radius;
                bubble.x = random.nextFloat() * getWidth();
                bubble.alpha = 50 + random.nextInt(100);
            }
        }
    }
    
    /**
     * Clase para representar una burbuja flotante
     */
    private static class FloatingBubble {
        float x, y;
        float radius;
        float speed;
        int color;
        int alpha;
        float oscillation;
        float oscillationPhase;
    }
}
