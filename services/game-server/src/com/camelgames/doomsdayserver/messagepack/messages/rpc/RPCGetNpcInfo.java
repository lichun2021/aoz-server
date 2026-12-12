package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNpcInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetNpcInfo {
    @MessageAction(action = RPCAction.getNpcInfo)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id")
        public long nodeId;

        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;
        
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getNpcInfo)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "npc")
        public ViewNpcInfo npcInfo;
        
        @MessageField(name = "inner_req", client = false)
        public RPCGetNpcInfo.Request innerReq;

        @MessageField(name = "j")
        public List<String> jumpIds = Lists.newArrayList();

        @MessageField(name = "wbbr")
        public List<Reward> wildBeastBoxRewards = Lists.newArrayList();
    }
}
