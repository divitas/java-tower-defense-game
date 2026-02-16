package org.projects.game.entities;

import java.awt.*;

public abstract class Entity {
    protected double x;
    protected double y;
    protected boolean active;

    public Entity(double x, double y) {
        this.x = x;
        this.y = y;
        this.active = true;
    }

    public abstract void update(double deltaTime);
    public abstract void render(Graphics2D g2d);

    public double getX() {return x;}
    public double getY() {return y;}
    public boolean isActive() {return active;}
    public void setActive(boolean active) {this.active = active;}
}
