package com.camelgames.robot.player.reqmsg;

import akka.actor.typed.ActorRef;
import com.camelgames.robot.player.rspmsg.QueryPlayerInfoRsp;
import com.camelgames.robot.util.PlayerStrategy;

public class AllianceDonate extends PlayerReq {
    public final PlayerStrategy playerStrategy;
    public final ActorRef<QueryPlayerInfoRsp> replyTo;

    public AllianceDonate(PlayerStrategy strategy, ActorRef<QueryPlayerInfoRsp> replyTo) {
        this.playerStrategy = strategy;
        this.replyTo = replyTo;
    }
}
