package org.projects.patterns.behavioral.attack;

import org.projects.game.entities.Enemy;

import java.util.List;

public class FirstEnemyStrategy implements AttackStrategy {
    @Override
    public Enemy selectTarget(double towerX, double towerY, double range, List<Enemy> enemies) {
        for(Enemy enemy : enemies) {
            if(enemy.isDead()) continue;

            double dx = enemy.getX() - towerX;
            double dy = enemy.getY() - towerY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if(distance <= range) {
                return enemy;
            }
        }
        return null;
    }

    @Override
    public String getStrategyName() {
        return "First";
    }
}
