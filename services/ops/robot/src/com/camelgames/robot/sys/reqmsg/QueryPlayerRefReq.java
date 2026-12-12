package com.camelgames.robot.sys.reqmsg;

import akka.actor.typed.ActorRef;
import com.camelgames.robot.sys.rspmsg.QueryPlayerRefRsp;

public class QueryPlayerRefReq extends SysReq {
    public final long playerId;
    public final ActorRef<QueryPlayerRefRsp> replyTo;

    public QueryPlayerRefReq(long playerId, ActorRef<QueryPlayerRefRsp> replyTo) {
        this.playerId = playerId;
        this.replyTo = replyTo;
    }
}
