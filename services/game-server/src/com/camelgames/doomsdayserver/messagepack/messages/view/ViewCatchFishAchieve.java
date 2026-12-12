package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCatchFishAchieve extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "t")
    public int type;
    @MessageField(name = "desc")
    public String desc;
    @MessageField(name = "detail")
    public String detail;
    @MessageField(name = "icon")
    public String icon;
    @MessageField(name = "c_l")
    public List<Integer> condList;
    @MessageField(name = "r_l")
    public List<Reward> rewardList;
    @MessageField(name = "s", comments = "0进行中,1已完成,2已领奖")
    public int state;
    @MessageField(name = "p", comments = "任务进度")
    public int progress;
    @MessageField(name = "p_m", comments = "任务进度最大值")
    public int progressMax;
    @MessageField(name = "order")
    public int order;
    @Override
    public Object getUniqueKey() {
        return id;
    }
    
}
