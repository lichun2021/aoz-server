package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewRealmExciteTask extends MessageBase {

    public Integer showOrder;

    @MessageField(name = "task_id")
    public Integer taskId;

    @MessageField(name = "d")
    public String desc;

    @MessageField(name = "c")
    public List<Integer> conditions = Lists.newArrayList();

}
