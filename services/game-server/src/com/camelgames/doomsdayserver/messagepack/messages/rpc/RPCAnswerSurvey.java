package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurveyAnswerQuestion;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAnswerSurvey {

    @MessageAction(action = RPCAction.answerSurvey)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "act_id")
        public Long activityId;

        @MessageField(name = "ans")
        public List<ViewSurveyAnswerQuestion> answers = Lists.newArrayList();

    }

    @MessageAction(action = RPCAction.answerSurvey)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r")
        public List<Reward> rewards;
        
        @MessageField(name = "a")
        public Integer answered;

    }

}
