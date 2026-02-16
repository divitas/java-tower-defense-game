package org.projects.patterns.behavioral;

import org.projects.patterns.creational.GameState;

public interface GameStateObserver {
    void onGameStateChanged(GameState state, int money, int lives, int wave, int score);
}
