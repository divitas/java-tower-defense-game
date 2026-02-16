package org.projects.patterns.behavioral.handler;

public class ShieldHandler extends DamageHandler {
    private double shieldStrength;

    public ShieldHandler(double shieldStrength) {
        this.shieldStrength = shieldStrength;
    }

    @Override
    public double processDamage(double damage) {
        if (shieldStrength > 0) {
            double absorbed = Math.min(damage, shieldStrength);
            shieldStrength -= absorbed;
            damage -= absorbed;
        }

        return nextHandler != null ? nextHandler.processDamage(damage) : damage;
    }

    public double getShieldStrength() {
        return shieldStrength;
    }
}
