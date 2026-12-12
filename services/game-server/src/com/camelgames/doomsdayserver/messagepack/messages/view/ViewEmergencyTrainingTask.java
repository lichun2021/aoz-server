package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewEmergencyTrainingTask extends MessageBase implements ArrayView{
    
    @MessageField(name = "idx", comments = "排序")
    public Integer index;
    @MessageField(name = "id", comments = "任务ID")
    public Integer id;
    @MessageField(name = "s")
    public Integer state; 
    @MessageField(name = "c")
    public Integer count;
    @MessageField(name = "t")
    public Integer target;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "j")
    public Integer jump;
    // @MessageField(name = "e", comments = "任务过期时间")
    // public Long expire;
    @MessageField(name = "star")
    public Integer star;
    @MessageField(name = "title")
    public String title;
    @MessageField(name = "desc")
    public String desc;
    @MessageField(name = "icon")
    public String icon;
    public String typeId;
    public long acceptTime;
    // 如果是刷新必出的任务, 需要记录一下任务池的ID
    public Integer mustTaskId;
    public boolean isOld = false;
    
    public boolean isMust() {
        return mustTaskId > 0;
    }

    @Override
    public Integer getUniqueKey() {
        return id;
    }
}
