package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewAllianceGroup extends MessageBase {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "participants")
    public List<ViewUserSimple> participants = Lists.newArrayList(); // 参与人

    @MessageField(name = "organise")
    public ViewUserSimple organiser; // 发起人

    @MessageField(name = "create_time")
    public int createTime; // 创建时间

}
