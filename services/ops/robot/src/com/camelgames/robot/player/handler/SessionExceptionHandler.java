package com.camelgames.robot.player.handler;

import com.camelgames.robot.msg.MsgHandler;
import com.camelgames.robot.player.PlayerActor;
import com.camelgames.robot.player.reqmsg.SessionException;

public class SessionExceptionHandler implements MsgHandler<PlayerActor, SessionException> {

    @Override
    public void handle(PlayerActor related, SessionException recved) throws Exception {
        related.getPlayer().log("{} cause={}", recved.desc, recved.cause == null ? "null" : recved.cause.getMessage());
    }

}
