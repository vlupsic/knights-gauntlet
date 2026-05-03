package com.vlupsic.gauntlet.error;

public class InvalidMoveException extends GameException {
    public InvalidMoveException(String message) {
        super("INVALID_MOVE", message);
    }
}
