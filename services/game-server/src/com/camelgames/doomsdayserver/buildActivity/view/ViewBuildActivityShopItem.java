package com.camelgames.doomsdayserver.buildActivity.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBuildActivityShopItem extends MessageBase {
    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "w")
    public Reward wares;
    @MessageField(name = "c")
    public Reward cost;
    @MessageField(name = "l", comments = "剩余购买次数")
    public Integer left;
    @MessageField(name = "ub", comments = "爱心购买解锁")
    public Integer unlockBuy;
    @MessageField(name = "i_n", comments = "新道具")
    public Boolean isNew;
}
