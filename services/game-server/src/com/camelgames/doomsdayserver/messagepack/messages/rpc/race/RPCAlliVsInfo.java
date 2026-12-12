package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChampionVs;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsInfo {

    @MessageAction(action = RPCAction.alliVsInfo)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
        @MessageField(name = "aid", client = false)
        public Long allianceId;
    }

    @MessageAction(action = RPCAction.alliVsInfo)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "ws32")
        public List<ViewChampionVs> war32;
        @MessageField(name = "ws4")
        public ViewChampionVs ws4;
        @MessageField(name = "ir", client = false)
        public RPCAlliVsInfo.Request innerReq;
        @MessageField(name = "a_s")
        public boolean applySuccess;
        @MessageField(name = "jm")
        public Integer joinMember;
        @MessageField(name = "e")
        public Boolean eliminate;
        @MessageField(name = "tl")
        public Integer timeLeft;
        @MessageField(name = "s_t")
        public Boolean sendTroop;
        @MessageField(name = "fight")
        public Boolean fight;
        @MessageField(name = "alli_s")
        public String alliStr;
    }

}
