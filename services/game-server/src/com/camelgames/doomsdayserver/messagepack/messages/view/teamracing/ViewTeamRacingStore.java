package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTeamRacingStore extends MessageBase {

    @MessageField(name = "b_i", comments = "物品ID")
    public Integer buyIdx;

    @MessageField(name = "g", comments = "物品gid")
    public int gid;

    @MessageField(name = "l", comments = "物品lvl")
    public int lvl;

    @MessageField(name = "cb", comments = "已经购买数量")
    public int curBuy;

    @MessageField(name = "mb", comments = "最大购买数量")
    public int maxBuy;

    @MessageField(name = "r", comments = "积分兑换单价")
    public int price;

    @MessageField(name = "ul", comments = "解锁等级")
    public int unlockLvl;

}