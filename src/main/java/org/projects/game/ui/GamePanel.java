package org.projects.game.ui;


import org.projects.game.entities.*;
import org.projects.game.managers.*;
import org.projects.patterns.creational.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.List;

/**
 * Main game rendering panel with game loop
 */
public class GamePanel extends JPanel implements Runnable {
    private static final int FPS = 60;
    private final GameManager gameManager;
    private final WaveManager waveManager;
    private Thread gameThread;
    private boolean running;

    // Tower placement
    private TowerFactory selectedTowerFactory;
    private Tower selectedTower; // For showing range
    private Point ghostTowerPos;

    public GamePanel() {
        this.gameManager = GameManager.getInstance();
        this.waveManager = new WaveManager();

        int width = ResourceManager.GAME_WIDTH;
        int height = ResourceManager.GAME_HEIGHT;
        setPreferredSize(new Dimension(width, height));
        setBackground(ResourceManager.BG_COLOR);

        setupMouseListeners();
        setFocusable(true);
    }

    private void setupMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e);
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleMouseMove(e);
            }
        });
    }

    private void handleMouseClick(MouseEvent e) {
        if (gameManager.getCurrentState() != GameState.PLAYING) return;

        // Check if clicking on existing tower
        for (Tower tower : gameManager.getTowers()) {
            if (tower.contains(e.getX(), e.getY())) {
                selectTower(tower);
                return;
            }
        }

        // Deselect if clicking elsewhere
        if (selectedTower != null) {
            selectedTower.setShowRange(false);
            selectedTower = null;
            repaint();
            return;
        }

        // Place new tower
        if (selectedTowerFactory != null) {
            placeTower(e.getX(), e.getY());
        }
    }

    private void handleMouseMove(MouseEvent e) {
        if (selectedTowerFactory != null) {
            int gridSize = ResourceManager.GRID_SIZE;
            int gridX = (e.getX() / gridSize) * gridSize + gridSize / 2;
            int gridY = (e.getY() / gridSize) * gridSize + gridSize / 2;
            ghostTowerPos = new Point(gridX, gridY);
            repaint();
        }
    }

    private void selectTower(Tower tower) {
        if (selectedTower != null) {
            selectedTower.setShowRange(false);
        }
        selectedTower = tower;
        selectedTower.setShowRange(true);
        repaint();
    }

    private void placeTower(int x, int y) {
        // Snap to grid
        int gridSize = ResourceManager.GRID_SIZE;
        int gridX = (x / gridSize) * gridSize + gridSize / 2;
        int gridY = (y / gridSize) * gridSize + gridSize / 2;

        // Check if position is on path
        if (isOnPath(gridX, gridY)) {
            JOptionPane.showMessageDialog(this, "Cannot place tower on path!");
            return;
        }

        // Check if position is occupied
        for (Tower tower : gameManager.getTowers()) {
            if (Math.abs(tower.getX() - gridX) < gridSize/2 &&
                    Math.abs(tower.getY() - gridY) < gridSize/2) {
                JOptionPane.showMessageDialog(this, "Position occupied!");
                return;
            }
        }

        // Create tower
        Tower newTower = selectedTowerFactory.createTower(gridX, gridY);

        // Check if can afford
        if (!gameManager.canAfford(newTower.getCost())) {
            JOptionPane.showMessageDialog(this, "Not enough money!");
            return;
        }

        gameManager.addTower(newTower);
        repaint();
    }

    private boolean isOnPath(int x, int y) {
        List<Point2D.Double> path = waveManager.getPath();
        int gridSize = ResourceManager.GRID_SIZE;
        int tolerance = gridSize;

        for (int i = 0; i < path.size() - 1; i++) {
            Point2D.Double p1 = path.get(i);
            Point2D.Double p2 = path.get(i + 1);

            if (isPointNearLine(x, y, p1.x, p1.y, p2.x, p2.y, tolerance)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPointNearLine(double px, double py, double x1, double y1,
                                    double x2, double y2, double tolerance) {
        double A = px - x1;
        double B = py - y1;
        double C = x2 - x1;
        double D = y2 - y1;

        double dot = A * C + B * D;
        double lenSq = C * C + D * D;
        double param = lenSq != 0 ? dot / lenSq : -1;

        double xx, yy;

        if (param < 0) {
            xx = x1;
            yy = y1;
        } else if (param > 1) {
            xx = x2;
            yy = y2;
        } else {
            xx = x1 + param * C;
            yy = y1 + param * D;
        }

        double dx = px - xx;
        double dy = py - yy;
        return Math.sqrt(dx * dx + dy * dy) < tolerance;
    }

    public void start() {
        if (gameThread == null || !running) {
            running = true;
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        double nsPerFrame = 1_000_000_000.0 / FPS;

        while (running) {
            long now = System.nanoTime();
            double deltaTime = (now - lastTime) / 1_000_000_000.0;
            lastTime = now;

            update(deltaTime);
            repaint();

            try {
                long sleepTime = (long) ((nsPerFrame - (System.nanoTime() - now)) / 1_000_000);
                if (sleepTime > 0) {
                    Thread.sleep(sleepTime);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void update(double deltaTime) {
        if (gameManager.getCurrentState() == GameState.PLAYING) {
            gameManager.update(deltaTime);
            waveManager.update(deltaTime);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2d);
        drawPath(g2d);

        // Draw entities
        for (Tower tower : gameManager.getTowers()) {
            tower.render(g2d);
        }

        for (Enemy enemy : gameManager.getEnemies()) {
            enemy.render(g2d);
        }

        for (Projectile proj : gameManager.getProjectiles()) {
            proj.render(g2d);
        }

        // Draw ghost tower
        if (ghostTowerPos != null && selectedTowerFactory != null) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            Tower ghostTower = selectedTowerFactory.createTower(ghostTowerPos.x, ghostTowerPos.y);
            ghostTower.render(g2d);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        // Draw game over overlay
        if (gameManager.getCurrentState() == GameState.GAME_OVER) {
            drawGameOver(g2d);
        }
    }

    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(ResourceManager.GRID_COLOR);
        int gridSize = ResourceManager.GRID_SIZE;

        for (int x = 0; x < getWidth(); x += gridSize) {
            g2d.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += gridSize) {
            g2d.drawLine(0, y, getWidth(), y);
        }
    }

    private void drawPath(Graphics2D g2d) {
        List<Point2D.Double> path = waveManager.getPath();
        g2d.setColor(ResourceManager.PATH_COLOR);
        g2d.setStroke(new BasicStroke(30));

        for (int i = 0; i < path.size() - 1; i++) {
            Point2D.Double p1 = path.get(i);
            Point2D.Double p2 = path.get(i + 1);
            g2d.drawLine((int) p1.x, (int) p1.y, (int) p2.x, (int) p2.y);
        }
    }

    private void drawGameOver(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setColor(ResourceManager.DANGER_COLOR);
        g2d.setFont(ResourceManager.getInstance().getTitleFont());
        String text = "GAME OVER";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        g2d.drawString(text, x, getHeight() / 2);

        g2d.setColor(ResourceManager.TEXT_COLOR);
        g2d.setFont(ResourceManager.getInstance().getNormalFont());
        text = "Score: " + gameManager.getScore();
        x = (getWidth() - g2d.getFontMetrics().stringWidth(text)) / 2;
        g2d.drawString(text, x, getHeight() / 2 + 40);
    }

    public void setSelectedTowerFactory(TowerFactory factory) {
        this.selectedTowerFactory = factory;
        if (selectedTower != null) {
            selectedTower.setShowRange(false);
            selectedTower = null;
        }
    }

    public void clearTowerSelection() {
        this.selectedTowerFactory = null;
        this.ghostTowerPos = null;
        if (selectedTower != null) {
            selectedTower.setShowRange(false);
            selectedTower = null;
        }
    }

    public void startNextWave() {
        waveManager.startWave();
    }

    public boolean isWaveInProgress() {
        return waveManager.isWaveInProgress();
    }
}
