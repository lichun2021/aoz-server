package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewTKSpy extends MessageBase {
    @MessageField(name = "dss")
    public List<Integer> solider;// 15.对方城内自己防守部队兵种和具体数量

    @MessageField(name = "techs")
    public List<Integer> techs;// 28.学院科技

    @MessageField(name = "t")
    public int spyTimes;

    @MessageField(name = "t_t")
    public int spyTotalTimes;

    @MessageField(name = "s_t")
    public int spyCount;
    
    @MessageField(name = "s_n")
    public int spyNeed;

    @MessageField(name = "s_i")
    public int serverId;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "a_s_i")
    public String alliShortName;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "user_id")
    public long userId;

    @MessageField(name = "i_b")
    public List<Integer> itemBuffs;
    
    @MessageField(name = "power")
    public Integer power;
    
    @MessageField(name = "buff_l")
    public List<Integer> buffList;
    
    @MessageField(name = "ins")
    public Integer inspire;
    
    @MessageField(name = "des")
    public Integer destroy;
    
    @MessageField(name = "s_u")
    public Long spyUser;

    @MessageField(name = "inh_c")
    public Integer inheritCount;

    @MessageField(name = "fcs_c")
    public Integer focusCount;
}
