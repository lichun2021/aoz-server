package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUraniumWishCardTask extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "t")
    public int type;
    @MessageField(name = "desc")
    public String desc;
    @MessageField(name = "target", comments = "最大值")
    public int target;
    @MessageField(name = "c", comments = "当前值")
    public int count;
    @MessageField(name = "j_id")
    public int jumpId;
    @MessageField(name = "r_times")
    public int rewardTimes;
}
