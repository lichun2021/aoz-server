package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMonsterConf extends MessageBase {
    @MessageField(name = "g", comments = "怪物id")
    public int gid;

    @MessageField(name = "t", comments = "怪物类型")
    public int type;

    @MessageField(name = "m_s", comments = "移动速度")
    public float moveSpeed;

    @MessageField(name = "s", comments = "怪物带来的死亡分值")
    public int score;

    @MessageField(name = "s_b", comments = "怪物速度buff,三元int数组")
    public List<Integer> speedBuff;

    @MessageField(name = "r_n", comments = "怪物资源名")
    public String resName;

    @MessageField(name = "r", comments = "怪物死亡后掉落的奖励")
    public List<Reward> reward;

}
