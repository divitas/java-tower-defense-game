package org.projects.game.entities;

import org.projects.game.managers.GameManager;
import org.projects.patterns.behavioral.attack.AttackStrategy;
import org.projects.patterns.behavioral.attack.FirstEnemyStrategy;

import java.awt.*;
import java.util.List;

public class Tower extends Entity {
    protected double damage;
    protected double range;
    protected double fireRate;
    protected int cost;
    protected Color color;
    protected String type;
    protected double size;
    private double timeSinceLastShot;
    protected AttackStrategy attackStrategy;
    private boolean showRange;

    public Tower(double x, double y, double damage, double range, double fireRate, int cost, Color color, String type) {
        super(x, y);
        this.damage = damage;
        this.range = range;
        this.fireRate = fireRate;
        this.cost = cost;
        this.color = color;
        this.type = type;
        this.size = 30;
        this.attackStrategy = new FirstEnemyStrategy();
        this.timeSinceLastShot = 0;
        this.showRange = false;
    }

    public void update(double deltaTime, java.util.List<Enemy> enemies) {
        timeSinceLastShot += deltaTime;

        double cooldown = 1.0 / fireRate;
        if (timeSinceLastShot >= cooldown) {
            Enemy target = attackStrategy.selectTarget(x, y, range, enemies);
            if (target != null) {
                shoot(target);
                timeSinceLastShot = 0;
            }

        }
    }

    protected void shoot(Enemy target) {
        Projectile proj = ProjectilePool.getInstance().getProjectile();
        proj.initialize(x, y, target, damage);
        GameManager.getInstance().addProjectile(proj);
    }

    @Override
    public void update(double deltaTime) {

    }

    @Override
    public void render(Graphics2D g2d) {
        // Draw range circle if selected
        if (showRange) {
            g2d.setColor(new Color(255, 255, 255, 30));
            int rangeSize = (int)(range * 2);
            g2d.fillOval((int)(x - range), (int)(y - range), rangeSize, rangeSize);
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.drawOval((int)(x - range), (int)(y - range), rangeSize, rangeSize);
        }

        // Draw tower base
        g2d.setColor(color.darker());
        g2d.fillRect((int)(x - size/2), (int)(y - size/2), (int)size, (int)size);

        // Draw tower top
        g2d.setColor(color);
        int topSize = (int)(size * 0.7);
        g2d.fillRect((int)(x - topSize/2), (int)(y - topSize/2), topSize, topSize);

        // Draw border
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect((int)(x - size/2), (int)(y - size/2), (int)size, (int)size);

    }

    public boolean contains(int px, int py) {
        return (px >= x - size/2 && px <= x + size/2 && py >= y - size/2 && py <= y + size/2);
    }

    public void setAttackStrategy(AttackStrategy strategy) {
        this.attackStrategy = strategy;
    }

    public double getDamage() { return damage; }
    public double getRange() { return range; }
    public double getFireRate() { return fireRate; }
    public int getCost() { return cost; }
    public String getType() { return type; }
    public void setShowRange(boolean show) { this.showRange = show; }
    public boolean isShowingRange() { return showRange; }

    protected void setDamage(double damage) { this.damage = damage; }
    protected void setRange(double range) { this.range = range; }
    protected void setFireRate(double fireRate) { this.fireRate = fireRate; }

}
