package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewInfTDWeekRank extends MessageBase {
    @MessageField(name = "m", comments = "当前字段变更为当前周四的时间,在周五的凌晨执行结算")
    public int monday; //对应周周一时间

    @MessageField(name = "r")
    public List<ViewUserSimple> ranks = Lists.newArrayList();

    @MessageField(name = "s_r")
    public ViewUserSimple selfRank;
}
