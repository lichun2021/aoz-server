package com.camelgames.doomsdayserver.threekingdom.views;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTkWarField extends MessageBase {

    @MessageField(name= "w_id", comments = "战场id")
    public Long warId;
    
    @MessageField(name = "a_m_g_s")
    public List<ViewTkWarAlliMsg> tkWarAlliMsgs = Lists.newArrayList();
    
    @MessageField(name = "s_t")
    public Long startTime;

    @MessageField(name = "e_t")
    public Long endTime;

    @MessageField(name = "v_w_s")
    public Integer threeKingdomStatus;
    
    @MessageField(name = "s_w")
    public Boolean selfWin;

    
}
