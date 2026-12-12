package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewCrossKingdomWarScore extends MessageBase {

    @MessageField(name = "a_server_id")
    public Integer attackserverId;

    @MessageField(name = "a_k_name")
    public String attackKingdomName;

    @MessageField(name = "a_s")
    public Integer attackScore;

    @MessageField(name = "d_server_id")
    public Integer defenceserverId;

    @MessageField(name = "d_k_name")
    public String defenceKingdomName;

    @MessageField(name = "d_s")
    public Integer defenceScore;

    @MessageField(name = "s_l")
    public List<ViewAlliance> scoreList = Lists.newArrayList();

}
