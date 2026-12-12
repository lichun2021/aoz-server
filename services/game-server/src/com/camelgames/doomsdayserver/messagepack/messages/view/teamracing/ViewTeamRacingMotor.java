package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTeamRacingMotor extends MessageBase {

    @MessageField(name = "id", comments = "赛车ID")
    public long id;

    @MessageField(name = "cid", comments = "赛车配置ID")
    public int confId;

    @MessageField(name = "g", comments = "赛车GID")
    public int gid;

    @MessageField(name = "l", comments = "赛车lvl")
    public int level;

    @MessageField(name = "c", comments = "赛车颜色,品质S/a/b/c,区间显示")
    public int color;

    @MessageField(name = "xp", comments = "赛车xp")
    public int xp;

    @MessageField(name = "o", comments = "赛车油量")
    public float oil;

    @MessageField(name = "sp", comments = "赛车speed")
    public float speed;

    @MessageField(name = "u", comments = "true:当前激活的车, false:当前未激活的车")
    public boolean used;

    @MessageField(name = "gho", comments = "赛车成长系数,hp")
    public float growOil;

    @MessageField(name = "gsp", comments = "赛车成长系数,speed")
    public float growSpeed;

    @MessageField(name = "isn", comments = "0:不是新的,=1:新的数量")
    public int newMotor;

    @MessageField(name = "hur", comments = "true:有,false:无")
    public Boolean hangUpReward;

}
