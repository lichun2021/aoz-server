package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAccumulatePaymentRuleMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAccumulateActivity {
    @MessageAction(action = RPCAction.queryAccumulateActivity)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryAccumulateActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rs")
        public List<ActivityAccumulatePaymentRuleMessage> ruleList;
        
        @MessageField(name = "tm")
        public Integer totalMojo;

        @MessageField(name = "dsc")
        public String desc;

        @MessageField(name = "an")
        public String activityName;

    }

}
