package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDungeonExplorerOnlyQueryAttackZombieScoreRankNum {
    @MessageAction(action = RPCAction.dungeonExplorerOnlyQueryAttackZombieScoreRankNum)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.dungeonExplorerOnlyQueryAttackZombieScoreRankNum)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_a_z_b_r", comments = "当前查询用户的排名,没有排行位置时此值为-1")
        public Integer curUserAttackZombieBossRank;

        @MessageField(name = "u_d_r", comments = "当前查询用户的排名,没有排行位置时此值为-1")
        public Integer curUserDungeonExplorerRank;
    }
}
