package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceTechData extends MessageBase {
    @MessageField(name = "b")
    public List<ViewAllianceBuilding> techBuildings = new ArrayList<ViewAllianceBuilding>();
    @MessageField(name = "di")
    public ViewUserDonateData donateInfo;
    @MessageField(name = "tec")
    public List<Integer> techs = new ArrayList<Integer>();

    static public class ViewUserDonateData extends MessageBase {
        @MessageField(name = "r_l_t")
        public int resLeftTimes;
        @MessageField(name = "r_r_t")
        public int resRefreshTime;
        @MessageField(name = "m_l_t")
        public int mojoLeftTimes;
        @MessageField(name = "m_r_t")
        public int mojoRefreshTime;
    }
}