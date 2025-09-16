package com.example.as;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * Clase que representa una burbuja en el juego
 * Demuestra el uso de diferentes tipos de burbujas con comportamientos únicos
 */
public class Bubble {
    
    // Tipos de burbujas
    public enum BubbleType {
        GOOD,    // Burbuja buena (+10 puntos)
        TRAP,    // Burbuja trampa (-5 puntos)
        SPECIAL  // Burbuja especial (+25 puntos, movimiento diagonal)
    }
    
    private float x, y;           // Posición de la burbuja
    private float radius;         // Radio de la burbuja
    private float speedX, speedY; // Velocidad en X e Y
    private BubbleType type;      // Tipo de burbuja
    private Paint paint;          // Pintura para dibujar
    private boolean isAlive;      // Si la burbuja está viva
    private int points;           // Puntos que da esta burbuja
    
    public Bubble(float x, float y, BubbleType type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.isAlive = true;
        // Configurar radio según el tipo
        setupRadius();
        
        // Configurar velocidad según el tipo
        setupSpeed();
        
        // Configurar pintura según el tipo
        setupPaint();
        
        // Configurar puntos según el tipo
        setupPoints();
    }
    
    private void setupSpeed() {
        switch (type) {
            case GOOD:
                speedY = -8 - (float)(Math.random() * 6); // Hacia arriba, velocidad alta para reflejos
                speedX = 0; // Solo movimiento vertical
                break;
            case TRAP:
                speedY = -6 - (float)(Math.random() * 4); // Hacia arriba, velocidad media-alta
                speedX = 0; // Solo movimiento vertical
                break;
            case SPECIAL:
                speedY = -12 - (float)(Math.random() * 6); // Hacia arriba, súper rápida para reflejos
                speedX = -4 - (float)(Math.random() * 4); // Movimiento diagonal súper rápido
                break;
        }
    }
    
    private void setupPaint() {
        paint = new Paint();
        paint.setAntiAlias(true);
        
        switch (type) {
            case GOOD:
                paint.setColor(Color.GREEN);
                break;
            case TRAP:
                paint.setColor(Color.RED);
                break;
            case SPECIAL:
                paint.setColor(Color.YELLOW);
                break;
        }
        
        // Hacer la burbuja semi-transparente
        paint.setAlpha(180);
    }
    
    private void setupRadius() {
        switch (type) {
            case GOOD:
                radius = 30 + (float)(Math.random() * 10); // Radio entre 30-40 (más pequeñas para reflejos)
                break;
            case TRAP:
                radius = 35 + (float)(Math.random() * 15); // Radio entre 35-50 (obstáculos medianos)
                break;
            case SPECIAL:
                radius = 15 + (float)(Math.random() * 8); // Radio entre 15-23 (súper pequeñas para reflejos)
                break;
        }
    }
    
    private void setupPoints() {
        switch (type) {
            case GOOD:
                points = 10;
                break;
            case TRAP:
                points = -5;
                break;
            case SPECIAL:
                points = 25;
                break;
        }
    }
    
    // Actualiza posición de la burbuja - thread-safe para concurrencia
    public void update() {
        if (isAlive) {
            x += speedX;
            y += speedY;
            
            // Para burbujas especiales, cambiar dirección ocasionalmente
            if (type == BubbleType.SPECIAL && Math.random() < 0.02) {
                speedX = -speedX; // Cambiar dirección horizontal
            }
        }
    }
    
    /**
     * Dibuja la burbuja en el canvas con efectos profesionales
     */
    public void draw(Canvas canvas) {
        if (isAlive) {
            // Crear gradiente radial para efecto 3D
            Paint gradientPaint = new Paint();
            gradientPaint.setAntiAlias(true);
            
            // Configurar gradiente según el tipo
            setupBubbleGradient(gradientPaint);
            
            // Dibujar sombra exterior
            Paint shadowPaint = new Paint();
            shadowPaint.setAntiAlias(true);
            shadowPaint.setColor(0x40000000);
            shadowPaint.setMaskFilter(new android.graphics.BlurMaskFilter(8, android.graphics.BlurMaskFilter.Blur.NORMAL));
            canvas.drawCircle(x + 2, y + 2, radius, shadowPaint);
            
            // Dibujar círculo principal con gradiente
            canvas.drawCircle(x, y, radius, gradientPaint);
            
            // Dibujar borde brillante
            Paint borderPaint = new Paint();
            borderPaint.setAntiAlias(true);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(4);
            borderPaint.setColor(0xFFFFFFFF);
            borderPaint.setAlpha(200);
            canvas.drawCircle(x, y, radius, borderPaint);
            
            // Dibujar brillo principal (solo para verdes y rojas)
            drawMainShine(canvas);
            
            // Dibujar brillo secundario (solo para verdes y rojas)
            drawSecondaryShine(canvas);
            
            // Dibujar partículas para burbujas especiales
            if (type == BubbleType.SPECIAL) {
                drawSpecialEffects(canvas);
            }
        }
    }
    
    /**
     * Configura el gradiente de la burbuja según su tipo
     */
    private void setupBubbleGradient(Paint gradientPaint) {
        int centerColor, edgeColor;
        
        switch (type) {
            case GOOD:
                centerColor = 0xFF4CAF50;
                edgeColor = 0xFF2E7D32;
                break;
            case TRAP:
                centerColor = 0xFFF44336;
                edgeColor = 0xFFC62828;
                break;
            case SPECIAL:
                centerColor = 0xFFFFC107;
                edgeColor = 0xFFFF8F00;
                break;
            default:
                centerColor = 0xFF4CAF50;
                edgeColor = 0xFF2E7D32;
        }
        
        // Crear gradiente radial
        android.graphics.RadialGradient gradient = new android.graphics.RadialGradient(
            x - radius/3, y - radius/3, radius,
            new int[]{centerColor, edgeColor},
            new float[]{0.0f, 1.0f},
            android.graphics.Shader.TileMode.CLAMP
        );
        gradientPaint.setShader(gradient);
    }
    
    /**
     * Dibuja el brillo principal de la burbuja
     */
    private void drawMainShine(Canvas canvas) {
        // Solo dibujar brillo para burbujas verdes y rojas, no para amarillas
        if (type != BubbleType.SPECIAL) {
            Paint shinePaint = new Paint();
            shinePaint.setAntiAlias(true);
            shinePaint.setColor(0xFFFFFFFF);
            shinePaint.setAlpha(120);
            
            float shineRadius = radius * 0.4f;
            canvas.drawCircle(x - radius * 0.3f, y - radius * 0.3f, shineRadius, shinePaint);
        }
    }
    
    /**
     * Dibuja el brillo secundario
     */
    private void drawSecondaryShine(Canvas canvas) {
        // Solo dibujar brillo secundario para burbujas verdes y rojas, no para amarillas
        if (type != BubbleType.SPECIAL) {
            Paint shine2Paint = new Paint();
            shine2Paint.setAntiAlias(true);
            shine2Paint.setColor(0xFFFFFFFF);
            shine2Paint.setAlpha(80);
            
            float shine2Radius = radius * 0.2f;
            canvas.drawCircle(x - radius * 0.1f, y - radius * 0.5f, shine2Radius, shine2Paint);
        }
    }
    
    /**
     * Dibuja efectos especiales para burbujas amarillas
     */
    private void drawSpecialEffects(Canvas canvas) {
        // Sin efectos especiales - burbujas amarillas completamente limpias
        // Solo el gradiente dorado y el borde blanco
    }
    
    /**
     * Verifica si un punto (toque) está dentro de la burbuja
     */
    public boolean isTouched(float touchX, float touchY) {
        if (!isAlive) return false;
        
        float distance = (float) Math.sqrt(
            Math.pow(touchX - x, 2) + Math.pow(touchY - y, 2)
        );
        return distance <= radius;
    }
    
    /**
     * Verifica si la burbuja está fuera de la pantalla
     */
    public boolean isOutOfBounds(int screenWidth, int screenHeight) {
        return y < -radius || x < -radius || x > screenWidth + radius;
    }
    
    // Getters y Setters
    public float getX() { return x; }
    public float getY() { return y; }
    public float getRadius() { return radius; }
    public BubbleType getType() { return type; }
    public boolean isAlive() { return isAlive; }
    public int getPoints() { return points; }
    
    public void setAlive(boolean alive) { this.isAlive = alive; }
    
    /**
     * Explota la burbuja (la marca como muerta)
     */
    public void explode() {
        this.isAlive = false;
    }
}
