package com.example.as;

/**
 * Clase que representa un puntaje de usuario
 */
public class UserScore {
    private String username;
    private int maxScore;
    private long timestamp;
    
    public UserScore() {
        // Constructor vacío para Firebase/JSON
    }
    
    public UserScore(String username, int maxScore) {
        this.username = username;
        this.maxScore = maxScore;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters y Setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public int getMaxScore() {
        return maxScore;
    }
    
    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return username + ": " + maxScore + " puntos";
    }
}
