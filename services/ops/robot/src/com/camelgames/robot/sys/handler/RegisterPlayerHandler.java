package com.camelgames.robot.sys.handler;

import akka.actor.typed.ActorRef;
import com.camelgames.robot.msg.Msg;
import com.camelgames.robot.msg.MsgHandler;
import com.camelgames.robot.player.PlayerActor;
import com.camelgames.robot.sys.SystemActor;
import com.camelgames.robot.sys.reqmsg.RegisterPlayer;

public class RegisterPlayerHandler implements MsgHandler<SystemActor, RegisterPlayer> {
    @Override
    public void handle(SystemActor related, RegisterPlayer recved) throws Exception {
        String name = PlayerActor.getUUID(recved.strategy.playerId);
        ActorRef<Msg> playerRef = related.getContext().spawn(PlayerActor.create(recved), name);
        related.getPlayerRefs().put(name, playerRef);
    }
}
