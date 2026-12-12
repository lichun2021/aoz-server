package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewRealmTaskActDay extends MessageBase {

    @MessageField(name = "t")
    public List<ViewRealmTaskAct> tasks = Lists.newArrayList();

    @MessageField(name = "d")
    public Integer day;

    @MessageField(name = "c_d")
    public Integer cur; // 0:已经结束 1:当天 2:未开启 3:只能领取

}
