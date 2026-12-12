package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewConnectTaskConf extends MessageBase {

    @MessageField(name = "t_id", comments = "任务Id")
    public int taskId;

    @MessageField(name = "p_id", comments = "位置Id")
    public int posId;
    @MessageField(name = "t", comments = "任务类型")
    public int taskType;
    @MessageField(name = "n", comments = "名称")
    public String name;

    @MessageField(name = "d", comments = "描述")
    public String desc;
    @MessageField(name = "i", comments = "图标")
    public String icon;

    @MessageField(name = "j", comments = "跳转")
    public int jump;

    @MessageField(name = "r", comments = "显示条件字段")
    public int requirementNum;

    @MessageField(name = "rds", comments = "对应奖励")
    public List<Reward> rwds;

}