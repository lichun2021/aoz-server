package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailWorldStageForceFinish extends MessageBase {

    @MessageField(name = "lv")
    public Integer stageLevel;
}
