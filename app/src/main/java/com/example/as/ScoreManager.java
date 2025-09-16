package com.example.as;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Gestor de puntuaciones y usuarios
 * Demuestra el uso de SharedPreferences para persistencia de datos
 */
public class ScoreManager {
    
    private static final String PREFS_NAME = "BubbleGameScores";
    private static final String KEY_USERS = "users";
    private static final String KEY_CURRENT_USER = "current_user";
    private static final String KEY_CURRENT_SCORE = "current_score";
    
    private SharedPreferences prefs;
    private List<UserScore> scores;
    private String currentUser;
    
    public ScoreManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.scores = new ArrayList<>();
        loadScores();
        loadCurrentUser();
    }
    
    /**
     * Registra un nuevo usuario
     */
    public boolean registerUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        // Verificar si el usuario ya existe
        if (userExists(username)) {
            return false;
        }
        
        // Crear nuevo usuario con puntuación 0
        UserScore newUser = new UserScore(username.trim(), 0);
        scores.add(newUser);
        saveScores();
        
        return true;
    }
    
    /**
     * Sugiere un nombre de usuario único basado en el nombre deseado
     */
    public String suggestUniqueUsername(String desiredUsername) {
        if (desiredUsername == null || desiredUsername.trim().isEmpty()) {
            return "usuario1";
        }
        
        String baseUsername = desiredUsername.trim();
        String suggestedUsername = baseUsername;
        int counter = 1;
        
        while (userExists(suggestedUsername)) {
            counter++;
            suggestedUsername = baseUsername + counter;
        }
        
        return suggestedUsername;
    }
    
    /**
     * Verifica si un usuario existe
     */
    public boolean userExists(String username) {
        for (UserScore score : scores) {
            if (score.getUsername().equalsIgnoreCase(username.trim())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Inicia sesión con un usuario
     */
    public boolean loginUser(String username) {
        if (userExists(username)) {
            currentUser = username.trim();
            saveCurrentUser();
            return true;
        }
        return false;
    }
    
    /**
     * Cierra sesión
     */
    public void logout() {
        currentUser = null;
        prefs.edit().remove(KEY_CURRENT_USER).apply();
    }
    
    /**
     * Inicia sesión como invitado
     */
    public void loginAsGuest() {
        currentUser = "INVITADO";
        // No guardar en SharedPreferences para invitados
    }
    
    /**
     * Verifica si el usuario actual es invitado
     */
    public boolean isGuestUser() {
        return "INVITADO".equals(currentUser);
    }
    
    /**
     * Actualiza la puntuación máxima del usuario actual
     */
    public void updateScore(int newScore) {
        if (currentUser == null || isGuestUser()) return;
        
        for (UserScore score : scores) {
            if (score.getUsername().equals(currentUser)) {
                if (newScore > score.getMaxScore()) {
                    score.setMaxScore(newScore);
                    score.setTimestamp(System.currentTimeMillis());
                    saveScores();
                    // Log para debug
                    System.out.println("Puntuación actualizada para " + currentUser + ": " + newScore);
                } else {
                    // Log para debug
                    System.out.println("Puntuación no actualizada para " + currentUser + ": " + newScore + " <= " + score.getMaxScore());
                }
                break;
            }
        }
    }
    
    /**
     * Obtiene la puntuación máxima del usuario actual
     */
    public int getCurrentUserMaxScore() {
        if (currentUser == null) return 0;
        
        for (UserScore score : scores) {
            if (score.getUsername().equals(currentUser)) {
                return score.getMaxScore();
            }
        }
        return 0;
    }
    
    /**
     * Obtiene el usuario actual
     */
    public String getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Obtiene la tabla de clasificación ordenada por puntuación
     */
    public List<UserScore> getLeaderboard() {
        List<UserScore> leaderboard = new ArrayList<>(scores);
        
        // Ordenar por puntuación descendente, luego por timestamp ascendente
        Collections.sort(leaderboard, new Comparator<UserScore>() {
            @Override
            public int compare(UserScore a, UserScore b) {
                if (a.getMaxScore() != b.getMaxScore()) {
                    return Integer.compare(b.getMaxScore(), a.getMaxScore()); // Descendente
                }
                return Long.compare(a.getTimestamp(), b.getTimestamp()); // Ascendente
            }
        });
        
        return leaderboard;
    }
    
    /**
     * Obtiene la posición del usuario actual en el ranking
     */
    public int getCurrentUserRank() {
        if (currentUser == null) return -1;
        
        List<UserScore> leaderboard = getLeaderboard();
        for (int i = 0; i < leaderboard.size(); i++) {
            if (leaderboard.get(i).getUsername().equals(currentUser)) {
                return i + 1; // Posición basada en 1
            }
        }
        return -1;
    }
    
    /**
     * Carga las puntuaciones desde SharedPreferences
     */
    private void loadScores() {
        String scoresJson = prefs.getString(KEY_USERS, "[]");
        try {
            JSONArray jsonArray = new JSONArray(scoresJson);
            scores.clear();
            
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                UserScore score = new UserScore();
                score.setUsername(jsonObject.getString("username"));
                score.setMaxScore(jsonObject.getInt("maxScore"));
                score.setTimestamp(jsonObject.getLong("timestamp"));
                scores.add(score);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            scores.clear();
        }
    }
    
    /**
     * Guarda las puntuaciones en SharedPreferences
     */
    private void saveScores() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (UserScore score : scores) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("username", score.getUsername());
                jsonObject.put("maxScore", score.getMaxScore());
                jsonObject.put("timestamp", score.getTimestamp());
                jsonArray.put(jsonObject);
            }
            prefs.edit().putString(KEY_USERS, jsonArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Carga el usuario actual
     */
    private void loadCurrentUser() {
        currentUser = prefs.getString(KEY_CURRENT_USER, null);
    }
    
    /**
     * Guarda el usuario actual
     */
    private void saveCurrentUser() {
        if (currentUser != null) {
            prefs.edit().putString(KEY_CURRENT_USER, currentUser).apply();
        }
    }
    
    /**
     * Obtiene el número total de usuarios registrados
     */
    public int getUserCount() {
        return scores.size();
    }
    
    /**
     * Elimina un usuario (para testing)
     */
    public boolean deleteUser(String username) {
        for (int i = 0; i < scores.size(); i++) {
            if (scores.get(i).getUsername().equals(username)) {
                scores.remove(i);
                saveScores();
                if (username.equals(currentUser)) {
                    logout();
                }
                return true;
            }
        }
        return false;
    }
}
