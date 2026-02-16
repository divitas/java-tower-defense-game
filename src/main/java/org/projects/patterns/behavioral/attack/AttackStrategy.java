package org.projects.patterns.behavioral.attack;

import org.projects.game.entities.Enemy;

import java.util.List;

public interface AttackStrategy {
    Enemy selectTarget(double towerX, double towerY, double range, List<Enemy> enemies);
    String getStrategyName();
}
