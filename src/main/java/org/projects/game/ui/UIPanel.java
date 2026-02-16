package org.projects.game.ui;


import org.projects.game.managers.GameManager;
import org.projects.game.managers.ResourceManager;
import org.projects.patterns.behavioral.GameStateObserver;
import org.projects.patterns.creational.*;

import javax.swing.*;
import java.awt.*;

/**
 * OBSERVER PATTERN: UI panel that observes game state changes
 */
public class UIPanel extends JPanel implements GameStateObserver {
    private final GameManager gameManager;
    private final GamePanel gamePanel;

    // UI Components
    private JLabel moneyLabel;
    private JLabel livesLabel;
    private JLabel waveLabel;
    private JLabel scoreLabel;
    private JButton startButton;
    private JButton pauseButton;
    private JButton nextWaveButton;

    private JButton basicTowerButton;
    private JButton sniperTowerButton;
    private JButton machineGunButton;

    private JTextArea patternsArea;

    public UIPanel(GamePanel gamePanel) {
        this.gameManager = GameManager.getInstance();
        this.gamePanel = gamePanel;

        // Register as observer
        gameManager.addObserver(this);

        setPreferredSize(new Dimension(ResourceManager.UI_PANEL_WIDTH,
                ResourceManager.GAME_HEIGHT));
        setBackground(ResourceManager.UI_BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initializeComponents();
    }

    private void initializeComponents() {
        // Title
        JLabel titleLabel = createStyledLabel("Tower Defense",
                ResourceManager.getInstance().getTitleFont());
        titleLabel.setForeground(ResourceManager.ACCENT_COLOR);
        add(titleLabel);
        add(Box.createVerticalStrut(20));

        // Game stats
        add(createStyledLabel("Game Stats", ResourceManager.getInstance().getNormalFont()));
        add(Box.createVerticalStrut(10));

        moneyLabel = createStyledLabel("Money: $500", null);
        moneyLabel.setForeground(ResourceManager.SUCCESS_COLOR);
        add(moneyLabel);

        livesLabel = createStyledLabel("Lives: 20", null);
        livesLabel.setForeground(ResourceManager.DANGER_COLOR);
        add(livesLabel);

        waveLabel = createStyledLabel("Wave: 0", null);
        add(waveLabel);

        scoreLabel = createStyledLabel("Score: 0", null);
        add(scoreLabel);

        add(Box.createVerticalStrut(20));

        // Game controls
        add(createStyledLabel("Controls", ResourceManager.getInstance().getNormalFont()));
        add(Box.createVerticalStrut(10));

        startButton = createStyledButton("Start Game");
        startButton.addActionListener(e -> {
            gameManager.startGame();
            startButton.setEnabled(false);
        });
        add(startButton);

        pauseButton = createStyledButton("Pause");
        pauseButton.setEnabled(false);
        pauseButton.addActionListener(e -> {
            if (gameManager.getCurrentState() == GameState.PLAYING) {
                gameManager.pauseGame();
                pauseButton.setText("Resume");
            } else if (gameManager.getCurrentState() == GameState.PAUSED) {
                gameManager.resumeGame();
                pauseButton.setText("Pause");
            }
        });
        add(pauseButton);

        nextWaveButton = createStyledButton("Next Wave");
        nextWaveButton.setEnabled(false);
        nextWaveButton.addActionListener(e -> {
            gamePanel.startNextWave();
            nextWaveButton.setEnabled(false);
        });
        add(nextWaveButton);

        add(Box.createVerticalStrut(20));

        // Tower selection
        add(createStyledLabel("Build Towers", ResourceManager.getInstance().getNormalFont()));
        add(Box.createVerticalStrut(10));

        basicTowerButton = createStyledButton("Basic Tower ($100)");
        basicTowerButton.setBackground(ResourceManager.getInstance().getColor("tower_basic"));
        basicTowerButton.addActionListener(e -> {
            gamePanel.setSelectedTowerFactory(new TowerFactory.BasicTowerFactory());
        });
        add(basicTowerButton);

        sniperTowerButton = createStyledButton("Sniper Tower ($150)");
        sniperTowerButton.setBackground(ResourceManager.getInstance().getColor("tower_sniper"));
        sniperTowerButton.addActionListener(e -> {
            gamePanel.setSelectedTowerFactory(new TowerFactory.SniperTowerFactory());
        });
        add(sniperTowerButton);

        machineGunButton = createStyledButton("MachineGun ($120)");
        machineGunButton.setBackground(ResourceManager.getInstance().getColor("tower_splash"));
        machineGunButton.addActionListener(e -> {
            gamePanel.setSelectedTowerFactory(new TowerFactory.MachineGunTowerFactory());
        });
        add(machineGunButton);

        JButton cancelButton = createStyledButton("Cancel Selection");
        cancelButton.addActionListener(e -> gamePanel.clearTowerSelection());
        add(cancelButton);

        add(Box.createVerticalStrut(20));

        // Design patterns info
        add(createStyledLabel("Design Patterns", ResourceManager.getInstance().getNormalFont()));
        add(Box.createVerticalStrut(5));

        patternsArea = new JTextArea();
        patternsArea.setEditable(false);
        patternsArea.setBackground(ResourceManager.BG_COLOR);
        patternsArea.setForeground(ResourceManager.TEXT_COLOR);
        patternsArea.setFont(ResourceManager.getInstance().getSmallFont());
        patternsArea.setText(
                "✓ Singleton\n" +
                        "✓ Factory Method\n" +
                        "✓ Builder\n" +
                        "✓ Strategy\n" +
                        "✓ Observer\n" +
                        "✓ Command\n" +
                        "✓ Decorator\n" +
                        "✓ State\n" +
                        "✓ Composite\n" +
                        "✓ Object Pool\n" +
                        "✓ Chain of Resp.\n" +
                        "✓ Facade\n" +
                        "✓ Flyweight"
        );
        patternsArea.setLineWrap(true);
        patternsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(patternsArea);
        scrollPane.setPreferredSize(new Dimension(200, 150));
        add(scrollPane);
    }

    private JLabel createStyledLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setForeground(ResourceManager.TEXT_COLOR);
        if (font != null) {
            label.setFont(font);
        } else {
            label.setFont(ResourceManager.getInstance().getNormalFont());
        }
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(220, 40));
        button.setFont(ResourceManager.getInstance().getSmallFont());
        button.setFocusPainted(false);
        return button;
    }

    @Override
    public void onGameStateChanged(GameState state, int money, int lives, int wave, int score) {
        // Update labels
        moneyLabel.setText("Money: $" + money);
        livesLabel.setText("Lives: " + lives);
        waveLabel.setText("Wave: " + wave);
        scoreLabel.setText("Score: " + score);

        // Update button states
        switch (state) {
            case PLAYING:
                pauseButton.setEnabled(true);
                pauseButton.setText("Pause");
                if (!gamePanel.isWaveInProgress()) {
                    nextWaveButton.setEnabled(true);
                }
                break;
            case PAUSED:
                pauseButton.setText("Resume");
                break;
            case GAME_OVER:
                pauseButton.setEnabled(false);
                nextWaveButton.setEnabled(false);
                basicTowerButton.setEnabled(false);
                sniperTowerButton.setEnabled(false);
                machineGunButton.setEnabled(false);
                break;
        }

        // Update tower buttons based on money
        basicTowerButton.setEnabled(money >= 100 && state == GameState.PLAYING);
        sniperTowerButton.setEnabled(money >= 150 && state == GameState.PLAYING);
        machineGunButton.setEnabled(money >= 120 && state == GameState.PLAYING);
    }
}
