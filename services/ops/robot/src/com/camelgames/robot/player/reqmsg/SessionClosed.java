package com.camelgames.robot.player.reqmsg;

public class SessionClosed extends PlayerReq {
    public final String desc;
    public final Throwable cause;

    public SessionClosed(String desc, Throwable cause) {
        this.desc = desc;
        this.cause = cause;
    }
}
