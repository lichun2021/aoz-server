package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewRealmExciteTaskGroup extends MessageBase {

    @MessageField(name = "g")
    public Integer groupId;

    public Integer groupOrder;

    @MessageField(name = "t_g")
    public List<ViewRealmExciteTask> taskGroups = Lists.newArrayList();

    @MessageField(name = "t")
    public String title;

    @MessageField(name = "d")
    public String desc;

    @MessageField(name = "p")
    public String pic;

}
