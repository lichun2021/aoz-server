package com.camelgames.robot.sys.handler;

import akka.actor.typed.ActorRef;
import com.camelgames.robot.msg.Msg;
import com.camelgames.robot.msg.MsgHandler;
import com.camelgames.robot.player.PlayerActor;
import com.camelgames.robot.sys.SystemActor;
import com.camelgames.robot.sys.reqmsg.QueryPlayerRefReq;
import com.camelgames.robot.sys.rspmsg.QueryPlayerRefRsp;

public class QueryPlayerRefReqHandler implements MsgHandler<SystemActor, QueryPlayerRefReq> {
    @Override
    public void handle(SystemActor related, QueryPlayerRefReq recved) throws Exception {
        ActorRef<Msg> playerRef = related.getPlayerRefs().get(PlayerActor.getUUID(recved.playerId));
        recved.replyTo.tell(new QueryPlayerRefRsp(playerRef));
    }
}
