package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewFarmInfo extends MessageBase {

    @MessageField(name = "l_c")
    public Integer leftCount;

    @MessageField(name = "r_t")
    public Integer recoverTime;

    @MessageField(name = "it")
    public List<ViewFarmInfoItem> items = new ArrayList<ViewFarmInfoItem>();

    @MessageField(name = "allis")
    public List<ViewAlliance> alliances = new ArrayList<ViewAlliance>();

    @MessageField(name = "tax")
    public List<Long> tax;

    public static class ViewFarmInfoItem extends MessageBase {
        @MessageField(name = "usr")
        public ViewUserSimple user;

        @MessageField(name = "f_c")
        public Integer farmedCount;

        @MessageField(name = "b_sp")
        public Integer baseSpeed;

        @MessageField(name = "a_sp")
        public Integer addSpeed;

        @MessageField(name = "s_c")
        public Integer soldierCount;

        @MessageField(name = "s_l")
        public Integer soldierLoad;
    }
}
