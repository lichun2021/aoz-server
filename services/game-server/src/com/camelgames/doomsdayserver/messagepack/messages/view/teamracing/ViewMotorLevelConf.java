package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMotorLevelConf extends MessageBase {

    @MessageField(name = "g", comments = "赛车GID")
    public int gid;

    @MessageField(name = "l", comments = "赛车lvl,减1")
    public int level;

    @MessageField(name = "c", comments = "升级消耗")
    public int costItem;

    @MessageField(name = "s", comments = "缩放")
    public float scale;

    @MessageField(name = "s_l", comments = "技能等级")
    public List<Integer> skillLevels;
}
