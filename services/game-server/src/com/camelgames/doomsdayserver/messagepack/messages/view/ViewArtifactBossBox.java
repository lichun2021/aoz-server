package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewArtifactBossBox extends MessageBase {

    @MessageField(name = "b_id")
    public Integer boxId;

    //    @MessageField(name = "s")
    //    public Integer status; // 1:不可领取 2:可领取 3:已领取 4:补领

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();


}
