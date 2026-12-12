package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliVsRewardInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAlliVsRewardInfo {

    @MessageAction(action = RPCAction.alliVsRewardInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.alliVsRewardInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewAlliVsRewardInfo> list = Lists.newArrayList();
    }

}
