package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.QuestionSurveyItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAnswerQuestionSurvey {

    @MessageAction(action = RPCAction.answerQuestionSurvey)
    public static class Request extends RequestMessage {
        @MessageField(name = "que_id")
        public int questionId;
        @MessageField(name = "anw")
        public int answerIndex;
    }

    @MessageAction(action = RPCAction.answerQuestionSurvey)
    public static class Response extends ResponseMessage {
        @MessageField(name = "que")
        public QuestionSurveyItem question;
    }

}
