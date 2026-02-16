package org.projects.game.ui;


import org.projects.game.managers.ResourceManager;

import javax.swing.*;
import java.awt.*;

/**
 * Main game window
 */
public class GameFrame extends JFrame {

    public GameFrame() {
        setTitle("Tower Defense - Design Patterns Showcase");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Create main panel with game and UI
        GamePanel gamePanel = new GamePanel();
        UIPanel uiPanel = new UIPanel(gamePanel);

        setLayout(new BorderLayout());
        add(gamePanel, BorderLayout.CENTER);
        add(uiPanel, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);

        // Start game loop
        gamePanel.start();
    }
}
