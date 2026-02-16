package org.projects.patterns.structural;

import org.projects.game.entities.Tower;

import java.awt.*;

class FireRateUpgrade extends TowerDecorator {
    private static final double FIRE_RATE_MULTIPLIER = 1.5;
    private static final int UPGRADE_COST = 80;

    public FireRateUpgrade(Tower tower) {
        super(tower);
        this.setFireRate(tower.getFireRate() * FIRE_RATE_MULTIPLIER);
        this.cost = tower.getCost() + UPGRADE_COST;
    }

    @Override
    public void render(Graphics2D g2d) {
        super.render(g2d);
        // Draw upgrade indicator
        g2d.setColor(Color.YELLOW);
        g2d.fillRect((int)(x - 5), (int)(y + size/2 + 4), 10, 4);
    }
}
