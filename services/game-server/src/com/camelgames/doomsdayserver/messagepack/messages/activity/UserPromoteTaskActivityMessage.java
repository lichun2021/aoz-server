package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class UserPromoteTaskActivityMessage extends MessageBase implements ArrayView {

    @MessageField(name = "id")
    public long id; // 活动ID

    @MessageField(name = "t")
    public int type; // 活动类型

    @MessageField(name = "st")
    public long startTime; // 活动开始时间

    @MessageField(name = "et")
    public long endTime; // 活动结束时间

    @MessageField(name = "i")
    public String icon; // 活动图标

    @MessageField(name = "title")
    public String title;

    @MessageField(name = "desc")
    public String desc;

    @MessageField(name = "sr")
    public List<Integer> sendRewards = Lists.newArrayList(); // 奖励

    @MessageField(name = "cr")
    public List<Integer> canRewards = Lists.newArrayList(); // 可以奖励但是未领奖的

    @MessageField(name = "rules")
    public List<ActivityRuleMessage> rules = Lists.newArrayList(); // 排名奖励

    @MessageField(name = "sub_acts")
    public List<UserPromoteSubTaskMessage> subActivity = Lists.newArrayList();

    @MessageField(name = "s")
    public int score;

    @Override
    public Object getUniqueKey() {
        return id;
    }

}
