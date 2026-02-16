package org.projects.game.entities;

public class ProjectilePool {
    private static ProjectilePool instance;
    private static final int POOL_SIZE = 50;
    private final Projectile[] pool;
    private int nextAvailable;

    private ProjectilePool() {
        pool = new Projectile[POOL_SIZE];
        for (int i = 0; i < POOL_SIZE; i++) {
            pool[i] = new Projectile(0, 0);
            pool[i].setActive(false);
        }
        nextAvailable = 0;
    }

    public static synchronized ProjectilePool getInstance() {
        if (instance == null) {
            instance = new ProjectilePool();
        }
        return instance;
    }

    public Projectile getProjectile() {
        for (int i = 0; i < POOL_SIZE; i++) {
            int index = (nextAvailable + i) % POOL_SIZE;
            if (!pool[index].isActive()) {
                nextAvailable = (index + 1) % POOL_SIZE;
                return pool[index];
            }
        }

        Projectile proj = pool[nextAvailable];
        nextAvailable = (nextAvailable + 1) % POOL_SIZE;
        return proj;
    }

    public void returnProjectile(Projectile proj) {
        proj.setActive(false);
    }
}
