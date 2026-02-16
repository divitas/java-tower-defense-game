package org.projects.patterns.creational;

import org.projects.game.entities.Tower;
import org.projects.game.managers.ResourceManager;

public abstract class TowerFactory {

    public abstract Tower createTower(double x, double y);

    // Basic tower - balanced stats
    public static class BasicTowerFactory extends TowerFactory {
        @Override
        public Tower createTower(double x, double y) {
            return new Tower(
                    x, y,
                    20,  // damage
                    100, // range
                    1.0, // fire rate (1 shot/sec)
                    100, // cost
                    ResourceManager.getInstance().getColor("tower_basic"),
                    "Basic"
            );
        }
    }

    // Sniper tower - long range, slow fire rate, high damage
    public static class SniperTowerFactory extends TowerFactory {
        @Override
        public Tower createTower(double x, double y) {
            return new Tower(
                    x, y,
                    60,  // damage
                    180, // range
                    0.5, // fire rate
                    150, // cost
                    ResourceManager.getInstance().getColor("tower_sniper"),
                    "Sniper"
            );
        }
    }

    // Machine gun tower - short range, fast fire rate, low damage
    public static class MachineGunTowerFactory extends TowerFactory {
        @Override
        public Tower createTower(double x, double y) {
            return new Tower(
                    x, y,
                    10,  // damage
                    80,  // range
                    3.0, // fire rate
                    120, // cost
                    ResourceManager.getInstance().getColor("tower_splash"),
                    "MachineGun"
            );
        }
    }
}
