package org.projects.patterns.behavioral.attack;

import org.projects.game.entities.Enemy;

import java.util.List;

public class ClosestEnemyStrategy implements AttackStrategy {
    @Override
    public Enemy selectTarget(double towerX, double towerY, double range, List<Enemy> enemies) {
        Enemy closest = null;
        double minDistance = range;

        for(Enemy enemy : enemies) {
            if(enemy.isDead()) continue;

            double dx = enemy.getX() - towerX;
            double dy = enemy.getY() - towerY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if(distance <= range && distance < minDistance) {
                minDistance = distance;
                closest = enemy;
            }
        }

        return closest;
    }

    @Override
    public String getStrategyName() {
        return "Closest";
    }
}
