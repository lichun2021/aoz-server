package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewSurvivalAlliInfo extends MessageBase {

    @MessageField(name = "v1", client = false)
    public long id;
    @MessageField(name = "v2", client = false)
    public String name;
    @MessageField(name = "v3", client = false)
    public String shortName;
    @MessageField(name = "v4", client = false)
    public int language;
    @MessageField(name = "v5", client = false)
    public String flag;
    @MessageField(name = "v6", client = false)
    public long customFlag;
    @MessageField(name = "v7", client = false)
    public int customFlagEffect;
    @MessageField(name = "v8", client = false)
    public long power;
    @MessageField(name = "v9", client = false)
    public int serverId;
    @MessageField(name = "v10", client = false)
    public boolean demolish;
    @MessageField(name = "v11", client = false)
    public int memberCount;
    @MessageField(name = "v12", client = false)
    public boolean dismiss;
    @MessageField(name = "v13", client = false)
    public List<Long> familys = Lists.newArrayList();
    @MessageField(name = "rank",client = false,comments = "所在服务器排名")
    public int rank;
    @MessageField(name = "t_power", client = false,comments = "部队战力")
    public long troopPower;
    @MessageField(name = "t5_power", client = false,comments = "联盟前五玩家战力")
    public long top5Power;
    @MessageField(name = "t5_t_power", client = false,comments = "联盟前五玩家部队战力")
    public long top5TroopPower;
    @MessageField(name = "c_t_i",comments = "选择可参战时间")
    public List<Integer> chooseTime = new ArrayList<>();
    @MessageField(name = "ma_sc", comments = "匹配分")
    public long matchScore;
    @MessageField(name = "init_ma_sc", comments = "初始匹配分")
    public long initMatchScore;

    @MessageField(name = "m_c_l",comments = "主城等级")
    public int mainCityLevel;
    @MessageField(name = "c_s_e",comments = "主城皮肤特效")
    public int citySkinEffect;
    @MessageField(name = "s_op_t",comments = "服务器开服时间")
    public int serverOpenTime;
}
