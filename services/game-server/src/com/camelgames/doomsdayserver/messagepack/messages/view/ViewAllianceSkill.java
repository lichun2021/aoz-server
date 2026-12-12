package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.AllianceSkillStatus;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceSkill extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "gid")
    public Integer gid;
    @MessageField(name = "lv")
    public Integer level;
    @MessageField(name = "sta")
    public AllianceSkillStatus status;
    @MessageField(name = "tm_l")
    public Integer timeLeft;
    @MessageField(name = "xp")
    public Integer xp;
}
