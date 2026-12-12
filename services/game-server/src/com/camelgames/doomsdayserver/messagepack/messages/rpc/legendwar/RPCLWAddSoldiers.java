package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.google.common.collect.Lists;

public class RPCLWAddSoldiers {

    @MessageAction(action = RPCAction.lwAddSoldiers, internal = true, comments = "蛮荒-招募,使用士兵卡时同步数据到战场")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        @MessageField(name = "add_s", client = false, comments = "新增士兵")
        public List<Integer> soldiers = Lists.newArrayList();
    }

}
