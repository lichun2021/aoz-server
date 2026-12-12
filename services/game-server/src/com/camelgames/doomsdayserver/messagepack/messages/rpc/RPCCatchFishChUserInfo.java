package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCCatchFishChUserInfo {
    @MessageAction(action = RPCAction.catchFishChUserInfo, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "group", client = false)
        public int group;
        @MessageField(name = "aid", client = false)
        public long aid;
        @MessageField(name = "u_l", client = false)
        public List<Long> userIds;
        @MessageField(name = "score", client = false, comments = "加score分")
        public int score;
        @MessageField(name = "stolen", client = false, comments = "新的被偷次数")
        public int stolenTimes;
    }
}
