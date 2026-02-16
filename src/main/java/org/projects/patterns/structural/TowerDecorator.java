package org.projects.patterns.structural;

import org.projects.game.entities.Enemy;
import org.projects.game.entities.Tower;

import java.awt.*;
import java.util.List;

public abstract class TowerDecorator extends Tower {
    protected Tower decoratedTower;

    public TowerDecorator(Tower tower) {
        super(tower.getX(), tower.getY(), tower.getDamage(), tower.getRange(),
                tower.getFireRate(), tower.getCost(), Color.WHITE, tower.getType());
        this.decoratedTower = tower;
    }

    @Override
    public void update(double deltaTime, java.util.List<Enemy> enemies) {
        decoratedTower.update(deltaTime, enemies);
    }

    @Override
    public void render(Graphics2D g2d) {
        decoratedTower.render(g2d);
    }


}
