package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewTKWarFormation extends MessageBase {
    @MessageField(name = "n", comments = "防守的位置标识")
    public Integer nodeId;

    @MessageField(name = "userId")
    public Long userId;

    @MessageField(name = "def_c")
    public Integer defCount = 0;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "power")
    public Integer power = 0;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "isWar", comments = "是否参加过战斗")
    public Boolean battled;

    @MessageField(name = "fail", comments = "防守失败")
    public Boolean fail;
    
    @MessageField(name = "soldiers", comments = "派出的士兵")
    public List<Integer> soldiers;
    
    @MessageField(name = "k_soldiers", comments = "派出的士兵")
    public List<Integer> killSoldiers;
    
    @MessageField(name = "a_soldiers", comments = "派出的士兵")
    public List<Integer> allSoldiers;
    
    @MessageField(name = "buff_l")
    public List<Integer> buffList;
    
    @MessageField(name = "t_b_i")
    public List<Integer> titanBattleInfo;

    @MessageField(name = "t_s_i")
    public List<Integer> titanSkinInfo;

    @MessageField(name = "item_buffs")
    public List<Integer> itemBuffs;

    @MessageField(name = "spy", comments = "是否被侦察过")
    public Boolean spy;

    @MessageField(name = "ins" , comments = "鼓舞信息")
    public Integer inspire;
    
    @MessageField(name = "des")
    public Integer destroy;
    
    @MessageField(name = "techs", comments = "属性信息")
    public List<Integer> techs;

    @MessageField(name = "n_o", comments = "节点是否翻开 1表示翻开")
    public Integer nodeOpen;
    
    @MessageField(name = "l_d", comments = "幸运骰子相关信息")
    public ViewTKLuckyDice luckyDice;

    @MessageField(name = "inh_c")
    public Integer inheritCount;

    @MessageField(name = "fcs_c")
    public Integer focusCount;
}
