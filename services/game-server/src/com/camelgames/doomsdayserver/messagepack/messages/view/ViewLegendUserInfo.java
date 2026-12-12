package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewLegendUserInfo extends MessageBase {

    @MessageField(name = "v1", client = false)
    public long id;
    @MessageField(name = "v2", client = false)
    public String name;
    @MessageField(name = "v3", client = false)
    public int language;
    @MessageField(name = "v4", client = false)
    public long allianceId;
    @MessageField(name = "v5", client = false)
    public long systemIcon;
    @MessageField(name = "v6", client = false)
    public long customIcon;
    @MessageField(name = "v7", client = false)
    public int serverId;
    @MessageField(name = "v8", client = false)
    public int kingdomMemberGid;
    @MessageField(name = "v9", client = false)
    public int power;
    @MessageField(name = "v10", client = false)
    public int userLevel;
    @MessageField(name = "v11", client = false)
    public int allianceRank;
    @MessageField(name = "v12", client = false)
    public int iconBox;
    @MessageField(name = "v13", client = false)
    public int cityLevel;
    @MessageField(name = "v14", client = false)
    public int kingdomHelperGid;
    @MessageField(name = "v15", client = false)
    public int queen;//1 表示女总统
}
