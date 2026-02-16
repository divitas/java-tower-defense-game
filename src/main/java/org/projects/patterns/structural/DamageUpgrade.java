package org.projects.patterns.structural;

import org.projects.game.entities.Enemy;
import org.projects.game.entities.Tower;

import java.awt.*;
import java.util.List;

class DamageUpgrade extends TowerDecorator {
    private static final double DAMAGE_MULTIPLIER = 1.5;
    private static final int UPGRADE_COST = 100;

    public DamageUpgrade(Tower tower) {
        super(tower);
        this.setDamage(tower.getDamage() * DAMAGE_MULTIPLIER);
        this.cost = tower.getCost() + UPGRADE_COST;
    }

    @Override
    public void render(Graphics2D g2d) {
        super.render(g2d);
        g2d.setColor(Color.RED);
        g2d.fillRect((int)(x - 5), (int)(y - size/2 - 8), 10, 4);
    }

}
