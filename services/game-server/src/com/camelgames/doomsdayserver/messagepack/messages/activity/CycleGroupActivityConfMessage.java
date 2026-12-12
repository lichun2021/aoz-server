package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class CycleGroupActivityConfMessage extends MessageBase implements ArrayView {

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

    @MessageField(name = "scores")
    public List<ActivityTask> scores = Lists.newArrayList(); // 奖励

    @MessageField(name = "r_rwd")
    public List<ActivityRankReward> rankRewards = Lists.newArrayList(); // 排名奖励

    /**
     * 邮件的数据，具体格式根据 MailType 指定
     */
    @MessageField(name = "vm_ed")
    public MessageBase extData;

    @MessageField(name = "sub_acts")
    public List<CycleGroupSubActvity> subActivity = Lists.newArrayList();

    @MessageField(name = "r")
    public Boolean recommend; //是否勾选了推荐

    @MessageField(name = "w")
    public Integer weight;

    @Override
    public Object getUniqueKey() {
        return id;
    }

}
