package org.projects.patterns.behavioral.attack;

import org.projects.game.entities.Enemy;

import java.util.List;

public class StrongestEnemyStrategy implements AttackStrategy {
    @Override
    public Enemy selectTarget(double towerX, double towerY, double range, List<Enemy> enemies) {
        Enemy strongest = null;
        double maxHealth = 0;

        for(Enemy enemy : enemies) {
            if(enemy.isDead()) continue;

            double dx = enemy.getX() - towerX;
            double dy = enemy.getY() - towerY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if(distance <= range && enemy.getHealth() > maxHealth) {
                maxHealth = enemy.getHealth();
                strongest = enemy;
            }
        }

        return strongest;
    }

    @Override
    public String getStrategyName() {
        return "Strongest";
    }
}
