package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSurveyAnswerItem extends MessageBase {

    @MessageField(name = "a_i")
    public int answerId; // 问题ID

    @MessageField(name = "a_c")
    public int answerCate; // 0: 不带建议 1:带建议

    @MessageField(name = "a_t")
    public String answerText; //

}
