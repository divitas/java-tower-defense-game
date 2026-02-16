package org.projects.game.managers;

import org.projects.game.entities.Enemy;
import org.projects.game.entities.Projectile;
import org.projects.game.entities.ProjectilePool;
import org.projects.game.entities.Tower;
import org.projects.patterns.behavioral.GameStateObserver;
import org.projects.patterns.creational.GameState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameManager {
    private static GameManager instance;

    private final List<GameStateObserver> observers = new CopyOnWriteArrayList<>();

    private GameState currentState;
    private int money;
    private int lives;
    private int wave;
    private int score;

    private final List<Tower> towers = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();

    private static final int STARTING_MONEY = 500;
    private static final int STARTING_LIVES = 20;

    private GameManager() {
        reset();
    }

    public static synchronized GameManager getInstance() {
        if(instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    public void reset() {
        this.currentState = GameState.MENU;
        this.money = STARTING_MONEY;
        this.lives = STARTING_LIVES;
        this.wave = 0;
        this.score = 0;

        towers.clear();
        enemies.clear();
        projectiles.clear();

        notifyObservers();
    }

    public void startGame() {
        changeState(GameState.PLAYING);
    }

    public void pauseGame() {
        if (currentState == GameState.PLAYING) {
            changeState(GameState.PAUSED);
        }
    }

    public void resumeGame() {
        if (currentState == GameState.PAUSED) {
            changeState(GameState.PLAYING);
        }
    }

    public void gameOver() {
        changeState(GameState.GAME_OVER);
    }

    private void changeState(GameState newState) {
        this.currentState = newState;
        notifyObservers();
    }

    public void addObserver(GameStateObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(GameStateObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (GameStateObserver observer : observers) {
            observer.onGameStateChanged(currentState, money, lives, wave, score);
        }
    }

    public void addTower(Tower tower) {
        towers.add(tower);
        money -= tower.getCost();
        notifyObservers();
    }

    public void removeTower(Tower tower) {
        towers.remove(tower);
        money += tower.getCost() / 2; // Refund half the cost
        notifyObservers();
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    public void enemyReachedEnd(Enemy enemy) {
        lives -= enemy.getDamage();
        enemies.remove(enemy);
        notifyObservers();

        if(lives <= 0) {
            gameOver();
        }
    }

    public void enemyKilled(Enemy enemy) {
        money += enemy.getReward();
        score += enemy.getReward() * 10;
        enemies.remove(enemy);
        notifyObservers();
    }

    public void nextWave() {
        wave++;
        notifyObservers();
    }

    public void update(double deltaTime) {
        if (currentState != GameState.PLAYING) return;

        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            Enemy enemy = enemyIterator.next();
            enemy.update(deltaTime);

            if (enemy.hasReachedEnd()) {
                lives -= enemy.getDamage();
                enemyIterator.remove();
                notifyObservers();

                if (lives <= 0) {
                    gameOver();
                    return;
                }
            } else if (enemy.isDead()) {
                money += enemy.getReward();
                score += enemy.getReward() * 10;
                enemyIterator.remove();
                notifyObservers();
            }
        }

        for (Tower tower : towers) {
            tower.update(deltaTime, enemies);
        }

        Iterator<Projectile> projectileIterator = projectiles.iterator();
        while (projectileIterator.hasNext()) {
            Projectile projectile = projectileIterator.next();
            projectile.update(deltaTime);

            if (!projectile.isActive()) {
                ProjectilePool.getInstance().returnProjectile(projectile);
                projectileIterator.remove();
            }
        }
    }

    public GameState getCurrentState() { return currentState; }
    public int getMoney() { return money; }
    public int getLives() { return lives; }
    public int getWave() { return wave; }
    public int getScore() { return score; }
    public List<Tower> getTowers() { return new ArrayList<>(towers); }
    public List<Enemy> getEnemies() { return new ArrayList<>(enemies); }
    public List<Projectile> getProjectiles() { return new ArrayList<>(projectiles); }

    public boolean canAfford(int cost) {
        return money >= cost;
    }
}
