package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurveyQuestionItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQuerySurvey {

    @MessageAction(action = RPCAction.querySurvey)
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id")
        public Long activityId;

    }

    @MessageAction(action = RPCAction.querySurvey)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s")
        public List<ViewSurveyQuestionItem> surveyItem = Lists.newArrayList();

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

        @MessageField(name = "a")
        public Integer answered;
    }

}
