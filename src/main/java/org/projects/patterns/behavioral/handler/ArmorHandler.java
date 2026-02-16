package org.projects.patterns.behavioral.handler;

public class ArmorHandler extends DamageHandler {
    private double armorReduction;

    public ArmorHandler(double armorReduction) {
        this.armorReduction = Math.min(0.75, armorReduction);
    }

    @Override
    public double processDamage(double damage) {
        double reducedDamage = damage * (1 - armorReduction);
        if (nextHandler != null) {
            return nextHandler.processDamage(reducedDamage);
        }
        return reducedDamage;
    }
}
