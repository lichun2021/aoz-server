package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBountyMission extends MessageBase {
    
    @MessageField(name = "tid", comments = "赏金任务类型id")
    public String bountyTaskId;

    @MessageField(name = "ty", comments = "赏金任务类型id")
    public String bountyTaskTypeId;
    
    @MessageField(name = "star", comments = "任务的星级")
    public int star;
    
    @MessageField(name = "req", comments = "任务目标")
    public int  requirement;
    
    @MessageField(name = "b", comments = "赏金")
    public int bounty;
    
    @MessageField(name = "t", comments = "任务的时限，单位秒")
    public int taskTime;
    
    @MessageField(name = "val", comments = "正在进行的任务的当前进度")
    public int currentValue;
    
    @MessageField(name = "left", comments = "任务的剩余时间，单位秒")
    public int missionLeftTime;
    
    @MessageField(name = "stat", comments = "任务的状态，0=可领取 1=已领取 2=已完成 3=已逾期")
    public int status;
    
    @MessageField(name = "jump", comments = "任务跳转的id")
    public long jumpId;
    
    @MessageField(name = "title", comments = "标题")
    public String title;

    @MessageField(name = "content", comments = "描述")
    public String content;
    
    @MessageField(name = "pic", comments = "插图")
    public String pic;
    
    @MessageField(name = "idx", comments = "任务的索引，0起始")
    public int index;
}
