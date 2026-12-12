package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMotorColorConf extends MessageBase {

    @MessageField(name = "cid", comments = "赛车配置ID")
    public int confId;

    @MessageField(name = "g", comments = "赛车GID")
    public int gid;

    @MessageField(name = "c", comments = "赛车color,减1")
    public int color;

    @MessageField(name = "r", comments = "分解返还")
    public int retItem;

    @MessageField(name = "oil", comments = "赛车油量")
    public float oil;

    @MessageField(name = "sp", comments = "赛车speed")
    public float speed;

    @MessageField(name = "ghp", comments = "赛车成长系数,hp")
    public float growHP;

    @MessageField(name = "gsp", comments = "赛车成长系数,speed")
    public float growSpeed;

    @MessageField(name = "s", comments = "赛车可使用/可拥有skill")
    public List<Integer> skillIds;


}
