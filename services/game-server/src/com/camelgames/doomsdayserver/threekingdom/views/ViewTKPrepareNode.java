package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewTKPrepareNode extends MessageBase {

    @MessageField(name = "fa", comments = "节点布防的部队")
    public ViewTKDefFormation fa;
    
    @MessageField(name = "item_buffs", comments = "节点部署的道具")
    public List<Integer> itemBuffs;
    
    @MessageField(name = "it_u_user")
    public Long itemUserId;

    @MessageField(name = "it_u_n")
    public String name;
    @MessageField(name = "it_u_i")
    public Long icon;
    @MessageField(name = "it_u_ci")
    public Long customIcon;
}
