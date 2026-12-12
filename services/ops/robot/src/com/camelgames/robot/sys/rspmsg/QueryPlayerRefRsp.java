package com.camelgames.robot.sys.rspmsg;

import akka.actor.typed.ActorRef;
import com.camelgames.robot.msg.Msg;

public class QueryPlayerRefRsp extends SysRsp {
    public final ActorRef<Msg> playerRef;

    public QueryPlayerRefRsp(ActorRef<Msg> playerRefs) {
        this.playerRef = playerRefs;
    }
}
