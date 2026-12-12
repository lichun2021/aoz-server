package com.camelgames.robot.player.reqmsg;

public class SessionException extends PlayerReq {
    public final String desc;
    public final Throwable cause;

    public SessionException(String desc, Throwable cause) {
        this.desc = desc;
        this.cause = cause;
    }
}
