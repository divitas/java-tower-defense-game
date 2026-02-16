package org.projects.patterns.creational;

import org.projects.game.entities.Enemy;
import org.projects.game.managers.ResourceManager;
import org.projects.patterns.behavioral.handler.ArmorHandler;
import org.projects.patterns.behavioral.handler.DamageHandler;
import org.projects.patterns.behavioral.handler.ShieldHandler;

import java.awt.*;
import java.awt.geom.Point2D;

public abstract class EnemyFactory {

    public abstract Enemy createEnemy(double x, double y, java.util.List<Point2D.Double> path);

    // Concrete factories
    public static class BasicEnemyFactory extends EnemyFactory {
        @Override
        public Enemy createEnemy(double x, double y, java.util.List<Point2D.Double> path) {
            return new Enemy.Builder(x, y, path)
                    .health(100)
                    .speed(50)
                    .reward(10)
                    .damage(1)
                    .color(ResourceManager.getInstance().getColor("enemy_basic"))
                    .type("Basic")
                    .size(20)
                    .build();
        }
    }

    public static class FastEnemyFactory extends EnemyFactory {
        @Override
        public Enemy createEnemy(double x, double y, java.util.List<Point2D.Double> path) {
            return new Enemy.Builder(x, y, path)
                    .health(50)
                    .speed(100)
                    .reward(15)
                    .damage(1)
                    .color(ResourceManager.getInstance().getColor("enemy_fast"))
                    .type("Fast")
                    .size(15)
                    .build();
        }
    }

    public static class TankEnemyFactory extends EnemyFactory {
        @Override
        public Enemy createEnemy(double x, double y, java.util.List<Point2D.Double> path) {
            // Tank enemies have armor (Chain of Responsibility)
            DamageHandler armorHandler = new ArmorHandler(0.3); // 30% damage reduction

            return new Enemy.Builder(x, y, path)
                    .health(300)
                    .speed(30)
                    .reward(30)
                    .damage(2)
                    .color(ResourceManager.getInstance().getColor("enemy_tank"))
                    .type("Tank")
                    .size(25)
                    .damageHandler(armorHandler)
                    .build();
        }
    }

    public static class BossEnemyFactory extends EnemyFactory {
        @Override
        public Enemy createEnemy(double x, double y, java.util.List<Point2D.Double> path) {
            // Boss has both shield and armor
            DamageHandler shieldHandler = new ShieldHandler(100);
            DamageHandler armorHandler = new ArmorHandler(0.5);
            shieldHandler.setNext(armorHandler);

            return new Enemy.Builder(x, y, path)
                    .health(1000)
                    .speed(25)
                    .reward(100)
                    .damage(5)
                    .color(Color.MAGENTA)
                    .type("Boss")
                    .size(35)
                    .damageHandler(shieldHandler)
                    .build();
        }
    }
}
