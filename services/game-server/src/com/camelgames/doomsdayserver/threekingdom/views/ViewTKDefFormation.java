package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewTKDefFormation extends MessageBase {
    
    @MessageField(name = "n", comments = "防守的位置标识")
    public Integer nodeId;

    @MessageField(name = "userId")
    public Long userId;

    @MessageField(name = "soldiers", comments = "派出的士兵")
    public List<Integer> soldiers;

    @MessageField(name = "name")
    public String name;
    
    @MessageField(name = "power")
    public int power;
    
    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "buff_l")
    public List<Integer> buffList;

    @MessageField(name = "t_b_i")
    public List<Integer> titanBattleInfo;
    
    @MessageField(name = "t_s_i")
    public List<Integer> titanSkinInfo;

    @MessageField(name = "f_b_i")
    public List<Integer> fighterBattleInfo;
    @MessageField(name = "f_a_l")
    public Integer fighterAdvanceLevel;
    @MessageField(name = "f_s_g")
    public Integer fighterSkinGid;
    
    @MessageField(name = "ins" , comments = "鼓舞信息")
    public Integer inspire;
    
    @MessageField(name = "techs", comments = "属性信息")
    public List<Integer> techs;
}
