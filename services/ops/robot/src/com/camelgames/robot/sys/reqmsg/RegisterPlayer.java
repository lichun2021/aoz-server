package com.camelgames.robot.sys.reqmsg;

import com.camelgames.robot.util.PlayerStrategy;

public class RegisterPlayer extends SysReq {
    public final PlayerStrategy strategy;

    public RegisterPlayer(PlayerStrategy strategy) {
        this.strategy = strategy;
    }
}
