package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUnrivaledMonthlyActivityShow extends MessageBase {

    @MessageField(name = "id")
    public long id;

    @MessageField(name = "r")
    public int rank;

    @MessageField(name = "s_id")
    public int serverId;

    @MessageField(name = "a_s_n")
    public String allianceShortName;

    @MessageField(name = "n")
    public String name;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "i_b")
    public Integer iconBox = 0;

    @MessageField(name = "h_g")
    public int heroGid;

    @MessageField(name = "h_s_g")
    public int heroSkinGid;
}
