package org.projects.patterns.behavioral.handler;

public abstract class DamageHandler {
    protected DamageHandler nextHandler;

    public DamageHandler setNextHandler(DamageHandler nextHandler) {
        this.nextHandler = nextHandler;
        return nextHandler;
    }

    public abstract double processDamage(double damage);

    public void setNext(DamageHandler armorHandler) {
        this.nextHandler = armorHandler;
    }
}

