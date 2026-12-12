package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBigHitTaskConf extends MessageBase {

    @MessageField(name = "t_id", comments = "任务Id")
    public int taskId;

    @MessageField(name = "t", comments = "任务类型")
    public int taskType;

    @MessageField(name = "r", comments = "显示条件字段")
    public int requirementNum;

    @MessageField(name = "d", comments = "描述")
    public String desc;

    @MessageField(name = "j", comments = "跳转")
    public int jump;


}