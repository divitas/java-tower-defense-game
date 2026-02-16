package org.projects.game.managers;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ResourceManager {
    private static ResourceManager instance;

    // Flyweight - shared color objects
    private final Map<String, Color> colorCache = new HashMap<>();

    // Game colors
    public static final Color BG_COLOR = new Color(34, 40, 49);
    public static final Color GRID_COLOR = new Color(57, 62, 70);
    public static final Color PATH_COLOR = new Color(48, 71, 94);
    public static final Color UI_BG = new Color(44, 50, 59);
    public static final Color TEXT_COLOR = new Color(238, 238, 238);
    public static final Color ACCENT_COLOR = new Color(0, 173, 181);
    public static final Color DANGER_COLOR = new Color(220, 53, 69);
    public static final Color SUCCESS_COLOR = new Color(40, 167, 69);

    // Fonts
    private Font titleFont;
    private Font normalFont;
    private Font smallFont;

    private ResourceManager() {
        initializeFonts();
        initializeColors();
    }

    public static synchronized ResourceManager getInstance() {
        if (instance == null) {
            instance = new ResourceManager();
        }
        return instance;
    }

    private void initializeFonts() {
        titleFont = new Font("Arial", Font.BOLD, 24);
        normalFont = new Font("Arial", Font.PLAIN, 14);
        smallFont = new Font("Arial", Font.PLAIN, 12);
    }

    private void initializeColors() {
        // Pre-cache common colors (Flyweight pattern)
        colorCache.put("tower_basic", new Color(100, 149, 237));
        colorCache.put("tower_sniper", new Color(255, 140, 0));
        colorCache.put("tower_splash", new Color(220, 20, 60));
        colorCache.put("enemy_basic", new Color(255, 69, 0));
        colorCache.put("enemy_fast", new Color(255, 215, 0));
        colorCache.put("enemy_tank", new Color(70, 130, 180));
        colorCache.put("projectile", new Color(255, 255, 100));
    }

    public Color getColor(String key) {
        return colorCache.getOrDefault(key, Color.WHITE);
    }

    public Font getTitleFont() { return titleFont; }
    public Font getNormalFont() { return normalFont; }
    public Font getSmallFont() { return smallFont; }

    // Game configuration constants
    public static final int GRID_SIZE = 40;
    public static final int GRID_COLS = 20;
    public static final int GRID_ROWS = 15;
    public static final int GAME_WIDTH = GRID_SIZE * GRID_COLS;
    public static final int GAME_HEIGHT = GRID_SIZE * GRID_ROWS;
    public static final int UI_PANEL_WIDTH = 250;
}
