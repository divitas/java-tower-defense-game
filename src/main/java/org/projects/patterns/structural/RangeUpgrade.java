package org.projects.patterns.structural;

import org.projects.game.entities.Tower;

import java.awt.*;

class RangeUpgrade extends TowerDecorator {
    private static final double RANGE_MULTIPLIER = 1.4;
    private static final int UPGRADE_COST = 75;

    public RangeUpgrade(Tower tower) {
        super(tower);
        this.setRange(tower.getRange() * RANGE_MULTIPLIER);
        this.cost = tower.getCost() + UPGRADE_COST;
    }

    @Override
    public void render(Graphics2D g2d) {
        super.render(g2d);
        // Draw upgrade indicator
        g2d.setColor(Color.BLUE);
        g2d.fillRect((int)(x + 5), (int)(y - size/2 - 8), 10, 4);
    }
}