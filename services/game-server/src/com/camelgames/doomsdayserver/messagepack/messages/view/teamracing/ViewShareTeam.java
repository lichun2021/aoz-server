package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewShareTeam extends MessageBase implements ArrayView {
    @MessageField(name = "n", comments = "队伍名字")
    public String name;

    @MessageField(name = "id", comments = "队伍Id")
    public long teamId;

    @MessageField(name = "l_c", comments = "队伍允许申请的品质下限")
    public int limitColor;

    @MessageField(name = "l_l", comments = "队伍允许申请的等级下限")
    public int limitLv;

    @MessageField(name = "m", comments = "当前队员的信息")
    public List<String> colorAndLvs = Lists.newArrayList();//color,lv,grow Oil,growSpeed

    @MessageField(name = "act_id")
    public long actId;

    @Override
    public Object getUniqueKey() {
        return teamId;
    }
}
