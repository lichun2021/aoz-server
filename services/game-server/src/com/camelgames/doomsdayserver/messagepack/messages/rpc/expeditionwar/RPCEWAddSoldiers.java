package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.google.common.collect.Lists;

public class RPCEWAddSoldiers {

    @MessageAction(action = RPCAction.ewAddSoldiers, internal = true, comments = "新远征-招募,使用士兵卡时同步数据到战场")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ewid", client = false, comments = "新远征warId")
        public Long expeditionWarId;
        @MessageField(name = "add_s", client = false, comments = "新增士兵")
        public List<Integer> soldiers = Lists.newArrayList();
    }

}
