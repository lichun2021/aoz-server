package com.camelgames.doomsdayserver.valleywar.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewFormation extends MessageBase {

    @MessageField(name = "n", comments = "防守的位置标识")
    public Integer nodeId;

    @MessageField(name = "userId")
    public Long userId;

    @MessageField(name = "def_c")
    public int defCount = 0;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "power")
    public int power = 0;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "soldiers", comments = "派出的士兵")
    public List<Integer> soldiers;

    @MessageField(name = "joinTime")
    public Long joinTime = Time.nowLong();

    @MessageField(name = "isWar", comments = "是否参加过战斗")
    public Boolean battled;

    @MessageField(name = "fail", comments = "防守失败")
    public boolean fail;
    
    @MessageField(name = "c_soldiers", comments = "派出的士兵")
    public List<Integer> curSoldiers;
    
    @MessageField(name = "k_soldiers", comments = "派出的士兵")
    public List<Integer> killSoldiers;
    
    @MessageField(name = "a_soldiers", comments = "派出的士兵")
    public List<Integer> allSoldiers;
    
    @MessageField(name = "buff_l")
    public List<Integer> buffList;

    @MessageField(name = "t_s_i")
    public List<Integer> titanSkinInfo;

    @MessageField(name = "item_buffs")
    public List<Integer> itemBuffs;

    @MessageField(name = "spy", comments = "是否被侦察过")
    public Boolean spy;

    @MessageField(name = "ins" , comments = "鼓舞信息")
    public Integer inspire;
    
    @MessageField(name = "techs", comments = "属性信息")
    public List<Integer> techs;

    @MessageField(name = "it_u_user",comments = "道具使用者")
    public Long itemUseUser;
    
    @MessageField(name = "n_s", comments = "据点积分")
    public Integer nodeScore;
}
