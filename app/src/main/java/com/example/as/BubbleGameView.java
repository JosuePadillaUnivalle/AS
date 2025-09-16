package com.example.as;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Vista personalizada para el juego de burbujas
 * Demuestra el uso de Canvas, detección de toques y manejo de listas thread-safe
 */
public class BubbleGameView extends View {
    
    private List<Bubble> bubbles;
    private Paint backgroundPaint;
    private Paint textPaint;
    private OnBubbleTouchedListener listener;
    
    // Interfaz para comunicar toques de burbujas al MainActivity
    public interface OnBubbleTouchedListener {
        void onBubbleTouched(Bubble bubble);
    }
    
    public BubbleGameView(Context context) {
        super(context);
        init();
    }
    
    public BubbleGameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public BubbleGameView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        // CopyOnWriteArrayList para acceso thread-safe desde múltiples threads
        bubbles = new CopyOnWriteArrayList<>();
        
        // Configurar pintura de fondo con gradiente
        backgroundPaint = new Paint();
        
        // Configurar pintura de texto mejorada
        textPaint = new Paint();
        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTextSize(52);
        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setShadowLayer(4, 2, 2, 0x80000000);
    }
    
    /**
     * Establece el listener para eventos de toque de burbujas
     */
    public void setOnBubbleTouchedListener(OnBubbleTouchedListener listener) {
        this.listener = listener;
    }
    
    // Agrega burbuja a la lista - thread-safe con CopyOnWriteArrayList
    public void addBubble(Bubble bubble) {
        bubbles.add(bubble);
    }
    
    /**
     * Remueve burbujas muertas de la lista
     */
    public void removeDeadBubbles() {
        bubbles.removeIf(bubble -> !bubble.isAlive());
    }
    
    /**
     * Obtiene todas las burbujas (para uso en threads)
     */
    public List<Bubble> getBubbles() {
        return bubbles;
    }
    
    /**
     * Limpia todas las burbujas
     */
    public void clearBubbles() {
        bubbles.clear();
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        // Dibujar fondo con gradiente profesional
        drawBackgroundGradient(canvas);
        
        // Dibujar todas las burbujas vivas
        for (Bubble bubble : bubbles) {
            if (bubble.isAlive()) {
                bubble.draw(canvas);
            }
        }
        
        // Dibujar mensaje si no hay burbujas
        if (bubbles.isEmpty()) {
            canvas.drawText("🎮 ¡TOCA PARA COMENZAR! 🎮", 
                getWidth() / 2f, getHeight() / 2f, textPaint);
        }
    }
    
    /**
     * Dibuja el fondo con gradiente profesional
     */
    private void drawBackgroundGradient(Canvas canvas) {
        // Crear gradiente vertical
        android.graphics.LinearGradient gradient = new android.graphics.LinearGradient(
            0, 0, 0, getHeight(),
            new int[]{0xFF1E3C72, 0xFF2A5298, 0xFF87CEEB, 0xFFB0E0E6},
            new float[]{0.0f, 0.3f, 0.7f, 1.0f},
            android.graphics.Shader.TileMode.CLAMP
        );
        backgroundPaint.setShader(gradient);
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);
        
        // Dibujar partículas de fondo
        drawBackgroundParticles(canvas);
    }
    
    /**
     * Dibuja partículas de fondo para efecto de profundidad
     */
    private void drawBackgroundParticles(Canvas canvas) {
        Paint particlePaint = new Paint();
        particlePaint.setAntiAlias(true);
        particlePaint.setColor(0x20FFFFFF);
        
        float time = System.currentTimeMillis() * 0.001f;
        for (int i = 0; i < 20; i++) {
            float x = (i * 73.7f) % getWidth();
            float y = (getHeight() - (time * 50 + i * 30) % (getHeight() + 100));
            float size = 2 + (i % 3);
            canvas.drawCircle(x, y, size, particlePaint);
        }
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float touchX = event.getX();
            float touchY = event.getY();
            
            // Verificar si se tocó alguna burbuja
            Bubble touchedBubble = null;
            Bubble blockingBubble = null;
            
            // Encontrar todas las burbujas en esa posición
            for (Bubble bubble : bubbles) {
                if (bubble.isTouched(touchX, touchY)) {
                    if (bubble.getType() == Bubble.BubbleType.TRAP) {
                        // Las burbujas rojas siempre tienen prioridad (bloquean)
                        blockingBubble = bubble;
                        break; // Si hay una roja, no importa qué más haya
                    } else if (bubble.getType() == Bubble.BubbleType.SPECIAL) {
                        // Las amarillas tienen prioridad sobre las verdes
                        if (touchedBubble == null || touchedBubble.getType() == Bubble.BubbleType.GOOD) {
                            touchedBubble = bubble;
                        }
                    } else if (bubble.getType() == Bubble.BubbleType.GOOD) {
                        // Las verdes solo se tocan si no hay amarillas
                        if (touchedBubble == null) {
                            touchedBubble = bubble;
                        }
                    }
                }
            }
            
            // Procesar el toque
            if (blockingBubble != null) {
                // Burbuja roja bloquea todo
                if (listener != null) {
                    listener.onBubbleTouched(blockingBubble);
                }
            } else if (touchedBubble != null) {
                // Burbuja verde o amarilla tocada
                if (listener != null) {
                    listener.onBubbleTouched(touchedBubble);
                }
            }
            
            return true;
        }
        return super.onTouchEvent(event);
    }
    
    /**
     * Actualiza todas las burbujas (llamado desde el thread principal)
     */
    public void updateBubbles() {
        for (Bubble bubble : bubbles) {
            bubble.update();
        }
        
        // Remover burbujas que salieron de la pantalla
        bubbles.removeIf(bubble -> bubble.isOutOfBounds(getWidth(), getHeight()));
    }
    
    /**
     * Obtiene el número de burbujas vivas
     */
    public int getBubbleCount() {
        return (int) bubbles.stream().filter(Bubble::isAlive).count();
    }
}
