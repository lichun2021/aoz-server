package com.camelgames.doomsdayserver.buildActivity.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBuildActivityFloor extends MessageBase {
    @MessageField(name = "f")
    public Integer floor;

    @MessageField(name = "uid")
    public Long userId;

    @MessageField(name = "s")
    public Integer serverId;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "i_b")
    public Integer iconBox = 0;

    @MessageField(name = "n")
    public String name;

    @MessageField(name = "as_name")
    public String alliancShortName;
}
