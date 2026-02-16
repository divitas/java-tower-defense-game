package org.projects.game.managers;


import org.projects.game.entities.Enemy;
import org.projects.patterns.creational.*;

import java.awt.geom.Point2D;
import java.util.*;

/**
 * Manages wave spawning and enemy creation using Factory pattern
 */
public class WaveManager {
    private final GameManager gameManager;
    private final List<Point2D.Double> path;
    private final Point2D.Double spawnPoint;

    private double timeSinceLastSpawn;
    private int enemiesSpawnedInWave;
    private int totalEnemiesInWave;
    private boolean waveInProgress;

    // Factories for different enemy types
    private final EnemyFactory basicFactory;
    private final EnemyFactory fastFactory;
    private final EnemyFactory tankFactory;
    private final EnemyFactory bossFactory;

    public WaveManager() {
        this.gameManager = GameManager.getInstance();
        this.path = createPath();
        this.spawnPoint = path.get(0);

        this.basicFactory = new EnemyFactory.BasicEnemyFactory();
        this.fastFactory = new EnemyFactory.FastEnemyFactory();
        this.tankFactory = new EnemyFactory.TankEnemyFactory();
        this.bossFactory = new EnemyFactory.BossEnemyFactory();

        this.waveInProgress = false;
    }

    private List<Point2D.Double> createPath() {
        List<Point2D.Double> pathPoints = new ArrayList<>();
        int gridSize = ResourceManager.GRID_SIZE;

        // Create a winding path across the screen
        pathPoints.add(new Point2D.Double(0, 7 * gridSize));
        pathPoints.add(new Point2D.Double(5 * gridSize, 7 * gridSize));
        pathPoints.add(new Point2D.Double(5 * gridSize, 3 * gridSize));
        pathPoints.add(new Point2D.Double(10 * gridSize, 3 * gridSize));
        pathPoints.add(new Point2D.Double(10 * gridSize, 11 * gridSize));
        pathPoints.add(new Point2D.Double(15 * gridSize, 11 * gridSize));
        pathPoints.add(new Point2D.Double(15 * gridSize, 7 * gridSize));
        pathPoints.add(new Point2D.Double(20 * gridSize, 7 * gridSize));

        return pathPoints;
    }

    public void startWave() {
        if (waveInProgress) return;

        gameManager.nextWave();
        int wave = gameManager.getWave();

        // Calculate enemies for this wave
        totalEnemiesInWave = calculateEnemiesForWave(wave);
        enemiesSpawnedInWave = 0;
        timeSinceLastSpawn = 0;
        waveInProgress = true;
    }

    private int calculateEnemiesForWave(int wave) {
        return 5 + (wave * 3); // Increases with each wave
    }

    public void update(double deltaTime) {
        if (!waveInProgress) return;

        timeSinceLastSpawn += deltaTime;

        // Spawn enemy every 1.5 seconds
        if (timeSinceLastSpawn >= 1.5 && enemiesSpawnedInWave < totalEnemiesInWave) {
            spawnEnemy();
            enemiesSpawnedInWave++;
            timeSinceLastSpawn = 0;
        }

        // Check if wave is complete
        if (enemiesSpawnedInWave >= totalEnemiesInWave &&
                gameManager.getEnemies().isEmpty()) {
            waveInProgress = false;
        }
    }

    private void spawnEnemy() {
        int wave = gameManager.getWave();
        Enemy enemy;

        // Use different factories based on wave and probability
        Random rand = new Random();
        int roll = rand.nextInt(100);

        if (wave % 5 == 0 && enemiesSpawnedInWave == totalEnemiesInWave - 1) {
            // Boss every 5 waves, as last enemy
            enemy = bossFactory.createEnemy(spawnPoint.x, spawnPoint.y, path);
        } else if (wave >= 3 && roll < 20) {
            // Tank enemies (20% chance from wave 3+)
            enemy = tankFactory.createEnemy(spawnPoint.x, spawnPoint.y, path);
        } else if (wave >= 2 && roll < 50) {
            // Fast enemies (30% chance from wave 2+)
            enemy = fastFactory.createEnemy(spawnPoint.x, spawnPoint.y, path);
        } else {
            // Basic enemies
            enemy = basicFactory.createEnemy(spawnPoint.x, spawnPoint.y, path);
        }

        gameManager.addEnemy(enemy);
    }

    public List<Point2D.Double> getPath() {
        return new ArrayList<>(path);
    }

    public boolean isWaveInProgress() {
        return waveInProgress;
    }
}
