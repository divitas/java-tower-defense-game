package org.projects.game.entities;

import org.projects.patterns.behavioral.handler.DamageHandler;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.List;

public class Enemy extends Entity{
    public static final int MAXIMUM_DISTANCE_OR_END = 5;
    private double maxHealth;
    private double health;
    private double speed;
    private int reward;
    private int damage;
    private Color color;
    private String type;
    private List<Point2D.Double> path;
    private int currentPathIndex;
    private double size;
    private DamageHandler damageHandler;

    private Enemy(Builder builder) {
        super(builder.x, builder.y);
        this.maxHealth = builder.maxHealth;
        this.health = builder.maxHealth;
        this.speed = builder.speed;
        this.reward = builder.reward;
        this.damage = builder.damage;
        this.color = builder.color;
        this.type = builder.type;
        this.path = builder.path;
        this.currentPathIndex = 0;
        this.size = builder.size;
        this.damageHandler = builder.damageHandler;
    }


    @Override
    public void update(double deltaTime) {
        if(isDead() || hasReachedEnd()) {
            return;
        }

        if(currentPathIndex < path.size()) {
            Point2D.Double target = path.get(currentPathIndex);

            double dx = target.x - x;
            double dy = target.y - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if(distance < MAXIMUM_DISTANCE_OR_END) {
                currentPathIndex++;
                if(currentPathIndex >= path.size()) {
                    active = false; // Enemy reached the end
                }
            } else {
                double moveDistance = speed * deltaTime;
                x += (dx / distance) * moveDistance;
                y += (dy / distance) * moveDistance;
            }
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        // Draw enemy
        g2d.setColor(color);
        g2d.fillOval((int)(x - size / 2), (int)(y - size / 2), (int)size, (int)size);

        // Draw health bar
        double healthPercent = health / maxHealth;
        int barWidth = (int)size;
        int barHeight = 4;
        int barX = (int)(x - (double) barWidth /2);
        int barY = (int)(y - size/2 - 8);

        g2d.setColor(Color.RED);
        g2d.fillRect(barX, barY, barWidth, barHeight);
        g2d.setColor(Color.GREEN);
        g2d.fillRect(barX, barY, (int)(barWidth * healthPercent), barHeight);

    }

    public void takeDamage(double damage) {
        // use chain of responsibility pattern for damage processing
        if(damageHandler != null) {
            damage = damageHandler.processDamage(damage);
        }

        health -= damage;
        if(health <= 0) {
            health = 0;
            active = false; // Enemy is dead
        }
    }

    public boolean isDead() {
        return health <= 0;
    }

    public boolean hasReachedEnd() {
        return currentPathIndex >= path.size() && !isDead();
    }

    public double getHealth() {return health;}
    public double getMaxHealth() {return maxHealth;}
    public int getReward() {return reward;}
    public int getDamage() {return damage;}
    public String getType() {return type;}
    public double getSize() {return size;}

    public static class Builder {
        private double x;
        private double y;
        private double maxHealth = 100;
        private double speed = 50;
        private int reward = 10;
        private int damage = 1;
        private Color color = Color.RED;
        private String type = "Basic";
        private double size = 20;
        private List<Point2D.Double> path;
        private DamageHandler damageHandler;

        public Builder(double x, double y, List<Point2D.Double> path) {
            this.x = x;
            this.y = y;
            this.path = path;
        }

        public Builder health(double maxHealth) {
            this.maxHealth = maxHealth;
            return this;
        }

        public Builder speed(double speed) {
            this.speed = speed;
            return this;
        }

        public Builder reward(int reward) {
            this.reward = reward;
            return this;
        }

        public Builder damage(int damage) {
            this.damage = damage;
            return this;
        }

        public Builder color(Color color) {
            this.color = color;
            return this;
        }

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder size(double size) {
            this.size = size;
            return this;
        }

        public Builder damageHandler(DamageHandler damageHandler) {
            this.damageHandler = damageHandler;
            return this;
        }

        public Enemy build() {
            return new Enemy(this);
        }
    }
}
