package com.vlupsic.gauntlet.error;

public class BattleNotFoundException extends GameException {
    public BattleNotFoundException(String id) {
        super("BATTLE_NOT_FOUND", "Battle " + id + " not found or has expired");
    }
}
