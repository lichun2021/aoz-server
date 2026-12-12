package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleReport extends MessageBase {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "atk")
    public Boolean attack;

    @MessageField(name = "node_id")
    public Integer nodeId;

    @MessageField(name = "win")
    public Boolean win;

    @MessageField(name = "p_id")
    public Long playBackId;

    @MessageField(name = "e_t")
    public int endTime;

}
