package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewStageTask extends MessageBase {

    @MessageField(name = "tid")
    public Integer taskId;

    @MessageField(name = "c")
    public Long current;

    @MessageField(name = "t")
    public Long target;

    @MessageField(name = "s")
    public Integer status; // 0:未完成 1:已完成,未领奖 2:已领奖

    @MessageField(name = "tr")
    public List<Reward> taskRewards = Lists.newArrayList();

    @MessageField(name = "gud")
    public String guide;

    @MessageField(name = "pt")
    public Integer processType;

    @MessageField(name = "tg")
    public Integer targetGid;

    @MessageField(name = "tl")
    public Integer targetLevel;

}
