package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewAlliBattleSpy extends MessageBase {

    @MessageField(name = "node_id")
    public Integer nodeId;
    @MessageField(name = "enemy_trs")
    public List<ViewAlliBattleSpyUser> enemy = Lists.newArrayList();
    @MessageField(name = "t")
    public Integer time;

}
