package com.camelgames.doomsdayserver.messagepack.messages.view.crossmine;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMineRegion extends MessageBase {
    @MessageField(name = "rid")
    public int regionId;

    @MessageField(name = "m_c")
    public int miningCount;

    @MessageField(name = "t_c")
    public int totalCount;

    @MessageField(name = "max_lv")
    public int maxMineLevel;//本区域矿配置最高等级

    @MessageField(name = "open_lv")
    public int openMineLevel;//本区域矿当前开启等级

    @MessageField(name = "min_lv")
    public int minMineLevel; //本区域矿配置最低等级

    @MessageField(name = "output") //本区域的矿的产量描述，代表从min_lv到max_lv的产量
    public List<Integer> mineOutput;

    @MessageField(name = "s_r_c")
    public Integer selfResourceCount;

    @MessageField(name = "s_n_lv")
    public Integer selfNodeLevel; //玩家占的矿的等级

    @MessageField(name = "max_user")
    public ViewUserSimple maxNodeUser;
}
