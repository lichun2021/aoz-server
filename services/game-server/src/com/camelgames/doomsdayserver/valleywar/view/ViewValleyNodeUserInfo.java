package com.camelgames.doomsdayserver.valleywar.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewValleyNodeUserInfo extends MessageBase {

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

    @MessageField(name = "item_buffs")
    public List<Integer> itemBuffs;

    @MessageField(name = "t_s_i")
    public List<Integer> titanSkinInfo;
    
    @MessageField(name = "ins" , comments = "鼓舞信息")
    public Integer inspire;
    
    @MessageField(name = "techs", comments = "属性信息")
    public List<Integer> techs;
    
    @MessageField(name = "i_u_uid")
    public Long itemUseUser;
}
