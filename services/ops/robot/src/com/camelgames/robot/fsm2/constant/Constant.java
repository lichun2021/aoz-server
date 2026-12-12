package com.camelgames.robot.fsm2.constant;

public enum Constant {
    DEFAULT0(0),
    TIMEOUT(600000),
    EXEC_STEP(500),
    GID_83886134(83886134),
    ;

    private final int id;

    Constant(int id) {
        this.id = id;
    }
    
    public int id() {
        return id;
    }
}
