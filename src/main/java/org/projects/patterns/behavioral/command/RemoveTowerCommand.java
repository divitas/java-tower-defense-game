package org.projects.patterns.behavioral.command;

import org.projects.game.entities.Tower;
import org.projects.game.managers.GameManager;

class RemoveTowerCommand implements Command {
    private final Tower tower;
    private final GameManager gameManager;
    private boolean executed = false;

    public RemoveTowerCommand(Tower tower) {
        this.tower = tower;
        this.gameManager = GameManager.getInstance();
    }

    @Override
    public void execute() {
        if (!executed) {
            gameManager.removeTower(tower);
            executed = true;
        }
    }

    @Override
    public void undo() {
        if (executed) {
            gameManager.addTower(tower);
            executed = false;
        }
    }
}

