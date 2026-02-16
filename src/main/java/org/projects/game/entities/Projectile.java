package org.projects.game.entities;

import org.projects.game.managers.ResourceManager;

import java.awt.*;

public class Projectile extends Entity {

    private Enemy target;
    private double damage;
    private double speed;
    private Color color;

    public Projectile(double x, double y) {
        super(x, y);
        this.speed = 300;
        this.color = ResourceManager.getInstance().getColor("projectile");
    }

    public void initialize(double x, double y, Enemy target, double damage) {
        this.x = x;
        this.y = y;
        this.target = target;
        this.damage = damage;
        this.active = true;
    }


    @Override
    public void update(double deltaTime) {
        if (target == null || target.isDead()) {
            active = false;
            return;
        }

        double dx = target.getX() - x;
        double dy = target.getY() - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 5) {
            target.takeDamage(damage);
            active = false;
        } else {
            double moveDistance = speed * deltaTime;
            x += (dx / distance) * moveDistance;
            y += (dy / distance) * moveDistance;
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.fillOval((int)(x - 3), (int)(y - 3), 6, 6);

        // Add glow effect
        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.fillOval((int)(x - 5), (int)(y - 5), 10, 10);
    }
}

