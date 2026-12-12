package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewSurveyQuestionItem extends MessageBase{

    @MessageField(name = "cid")
    public int currentIdx; // 第N题

    @MessageField(name = "tid")
    public int totalIdx; // 共N题

    @MessageField(name = "qid")
    public int questId; // 问题ID

    @MessageField(name = "qc")
    public int questCate; // 1:单选 2:多选 3:主观

    @MessageField(name = "qt")
    public String questText; //

    @MessageField(name = "ans")
    public List<ViewSurveyAnswerItem> answers = Lists.newArrayList();

}
