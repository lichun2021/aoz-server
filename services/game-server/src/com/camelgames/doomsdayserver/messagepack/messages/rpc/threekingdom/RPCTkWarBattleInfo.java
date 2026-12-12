package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarField;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkWarBattleInfo {
    @MessageAction(action = RPCAction.tkWarBattleInfo, comments = "战斗信息")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.tkWarBattleInfo, comments = "战斗信息")
    public static class Response extends ResponseMessage {
        

        @MessageField(name = "h")
        public List<ViewTkWarField> historyVf = Lists.newArrayList();

        @MessageField(name = "v_f")
        public List<ViewTkWarField> vf = Lists.newArrayList();

    }

}
