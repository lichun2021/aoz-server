package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarField;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarFormationInfo {
    @MessageAction(action = RPCAction.valleyWarBattleInfo, comments = "战斗信息")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.valleyWarBattleInfo, comments = "战斗信息")
    public static class Response extends ResponseMessage {
        

        @MessageField(name = "h")
        public List<ViewValleyWarField> historyVf = Lists.newArrayList();

        @MessageField(name = "v_f")
        public List<ViewValleyWarField> vf = Lists.newArrayList();

    }

}
