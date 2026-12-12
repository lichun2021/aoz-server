package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class QuestionSurveyItem extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "ind")
    public int index;
    @MessageField(name = "rc")
    public int rightCount;
    @MessageField(name = "tc")
    public int totalCount;
    @MessageField(name = "text")
    public List<String> text;
    @MessageField(name = "rew")
    public List<Reward> rewards;
    @MessageField(name = "ri")
    public Integer right;
    @MessageField(name = "ri_i")
    public Integer rightIndex;
}
