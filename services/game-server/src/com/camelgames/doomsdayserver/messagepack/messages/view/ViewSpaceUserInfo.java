package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSpaceUserInfo extends MessageBase {

    @MessageField(name = "v1")
    public long id;
    @MessageField(name = "v2")
    public String name;
    @MessageField(name = "v3")
    public int language;
    @MessageField(name = "v4")
    public long allianceId;
    @MessageField(name = "v5")
    public long systemIcon = UserIcon.SYS_ICON;
    @MessageField(name = "v6")
    public long customIcon = UserIcon.NO_ICON;
    @MessageField(name = "v7")
    public int serverId;
    @MessageField(name = "v8")
    public int kingdomMemberGid;
    @MessageField(name = "v9")
    public int iconBox;
    @MessageField(name = "v10")
    public long power;

}
