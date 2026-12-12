package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewLevelParamConf extends MessageBase {

    @MessageField(name = "t", comments = "类型")
    public int type;

    @MessageField(name = "n", comments = "名称")
    public String name;

    @MessageField(name = "v", comments = "数值")
    public float value;

}
