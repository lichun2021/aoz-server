package com.camelgames.doomsdayserver.grouppurchasing.view;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewGroupPurchasingAllianceInfo extends MessageBase {

    @MessageField(name = "i")
    public List<ViewGroupPurchasingInfo> info = Lists.newArrayList();
    
    @MessageField(name = "s")
    public Integer score;
    
    @MessageField(name = "b_g")
    public Integer buffGid;
    
    @MessageField(name = "f_b_g")
    public Integer firstBuffGid;
    
    @MessageField(name = "alli")
    public ViewAlliance bindAlli;
    
    @MessageField(name = "n_i_tip")
    public List<Integer> newItemTips;
}
