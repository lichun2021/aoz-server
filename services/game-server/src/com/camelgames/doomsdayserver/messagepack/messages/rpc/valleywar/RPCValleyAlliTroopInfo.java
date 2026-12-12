package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.valleywar.view.ViewAlliTroopInfo;
import com.google.common.collect.Lists;

public class RPCValleyAlliTroopInfo {

    @MessageAction(action = RPCAction.valleyAlliTroopInfo, comments = "联盟出战信息")
    public static class Request extends RequestMessage {

        @MessageField(name = "war_id")
        public long warId;

    }

    @MessageAction(action = RPCAction.valleyAlliTroopInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewAlliTroopInfo> list = Lists.newArrayList();

    }
}
