package com.camelgames.robot.player.reqmsg;

import akka.actor.typed.ActorRef;
import com.camelgames.robot.player.rspmsg.QueryPlayerInfoRsp;

public class GracefulLogin extends PlayerReq {
    public final ActorRef<QueryPlayerInfoRsp> replyTo;

    public GracefulLogin(ActorRef<QueryPlayerInfoRsp> replyTo) {
        this.replyTo = replyTo;
    }
}
