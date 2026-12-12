package com.camelgames.doomsdayserver.messagepack.messages.view.emergency;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEmergencyNode extends MessageBase {
    @MessageField(name = "s")
    public int stageId;
    @MessageField(name = "n")
    public int nodeId;
    @MessageField(name = "st", comments = "0 未连接 1 可挑战 2 已通过")
    public int status;
    @MessageField(name = "m")
    public ViewEmergencyMonster monster;
    @MessageField(name = "e_t")
    public int eventType;
    @MessageField(name = "ic")
    public boolean isChallenged;
}
