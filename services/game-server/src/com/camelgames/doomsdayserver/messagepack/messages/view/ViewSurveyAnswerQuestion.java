package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSurveyAnswerQuestion extends MessageBase {

    @MessageField(name = "qid")
    public int questId;

    @MessageField(name = "aids")
    public List<Integer> answerIds;

    @MessageField(name = "aa")
    public String answerAdvice;

}
