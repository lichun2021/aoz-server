package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewInCitywarActivityRank extends MessageBase {
    @MessageField(name = "act_id", comments = "活动id")
    public long activityId;
    @MessageField(name = "m_r")
    public ViewUserSimple myRank;
    @MessageField(name = "r", comments = "排名列表")
    public List<ViewUserSimple> ranks = Lists.newArrayList();

}
