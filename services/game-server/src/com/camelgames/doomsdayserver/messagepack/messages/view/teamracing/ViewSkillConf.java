package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSkillConf extends MessageBase {
    @MessageField(name = "g", comments = "技能id")
    public int gid;

    @MessageField(name = "l", comments = "等级,做了-1的操作显示需要+1")
    public int level;

    @MessageField(name = "v1", comments = "数值参数列表1")
    public List<Integer> value1;

    @MessageField(name = "v2", comments = "数值参数列表2")
    public List<Integer> value2;

    @MessageField(name = "v3", comments = "数值参数列表3")
    public List<Integer> value3;

    @MessageField(name = "v4", comments = "数值参数列表4")
    public List<Integer> value4;

}
