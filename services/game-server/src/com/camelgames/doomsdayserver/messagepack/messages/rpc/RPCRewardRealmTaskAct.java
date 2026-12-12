package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRewardRealmTaskAct {

    @MessageAction(action = RPCAction.rewardRealmTaskAct)
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id")
        public long activityId;

        @MessageField(name = "dbid")
        public long dbid;

    }

    @MessageAction(action = RPCAction.rewardRealmTaskAct)
    public static class Response extends ResponseMessage {

    }

}
