package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAccumulateConsumeRuleMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryAccumulateConsumeActivity {
    @MessageAction(action = RPCAction.queryAccumulateConsumeActivity)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryAccumulateConsumeActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rs")
        public List<ActivityAccumulateConsumeRuleMessage> ruleList;

        @MessageField(name = "tm")
        public Integer totalMojo;

        @MessageField(name = "dsc")
        public String desc;

        @MessageField(name = "an")
        public String activityName;

    }

}
