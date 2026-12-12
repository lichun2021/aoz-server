package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * 向目标服同步被偷鱼的玩家的分数
 * 
 * 
 * @author liming
 * @date   2022-06-17 16:16
 */
public class RPCCatchFishSynInfo {

    @MessageAction(action = RPCAction.catchFishSynInfo, internal = true)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "aid")
        public long aid;
        @MessageField(name = "u_id")
        public long userId;
        @MessageField(name = "s")
        public int score;
        @MessageField(name = "r")
        public RPCCatchFishSteal.Response response;
    }
}
