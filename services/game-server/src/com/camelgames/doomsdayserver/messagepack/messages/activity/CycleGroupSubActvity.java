package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class CycleGroupSubActvity extends MessageBase{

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
    
    @MessageField(name = "tid")
    public long taskId; // 活动ID
    
    @MessageField(name = "ttp")
    public int taskType; // task类型
 
    @MessageField(name = "tasks")
    public List<ActivityTask> tasks = Lists.newArrayList(); // 奖励
    
    @MessageField(name = "r_rwd")
    public List<ActivityRankReward> rankRewards = Lists.newArrayList(); // 排名奖励
    
    @MessageField(name = "points")
    public List<ActivityScorePoint> scorePoints = Lists.newArrayList(); // 奖励

    @MessageField(name = "w")
    public Integer weight;
}
