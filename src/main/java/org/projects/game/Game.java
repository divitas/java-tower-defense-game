package org.projects.game;

import org.projects.game.managers.GameManager;
import org.projects.game.managers.ResourceManager;
import org.projects.game.ui.GameFrame;

import javax.swing.*;

public class Game {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Initialize managers (Singletons)
            GameManager.getInstance();
            ResourceManager.getInstance();

            // Create and show game window
            GameFrame frame = new GameFrame();
            frame.setVisible(true);

            System.out.println("=== Tower Defense: Design Patterns Showcase ===");
            System.out.println("Patterns implemented:");
            System.out.println("1. Singleton - GameManager, ResourceManager");
            System.out.println("2. Factory Method - Enemy & Tower creation");
            System.out.println("3. Strategy - Attack behaviors");
            System.out.println("4. Observer - Game state updates");
            System.out.println("5. Command - Tower placement/removal");
            System.out.println("6. Decorator - Tower upgrades");
            System.out.println("7. State - Game states");
            System.out.println("8. Composite - Entity management");
            System.out.println("9. Object Pool - Projectiles");
            System.out.println("10. Builder - Complex entity creation");
            System.out.println("11. Chain of Responsibility - Damage processing");
            System.out.println("12. Facade - Simplified game interface");
        });
    }
}

