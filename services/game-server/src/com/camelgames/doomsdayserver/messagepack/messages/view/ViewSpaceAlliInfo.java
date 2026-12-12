package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSpaceAlliInfo extends MessageBase {

    @MessageField(name = "v1")
    public long id;
    @MessageField(name = "v2")
    public String name;
    @MessageField(name = "v3")
    public String shortName;
    @MessageField(name = "v4")
    public int language;
    @MessageField(name = "v5")
    public String flag;
    @MessageField(name = "v6")
    public long customFlag;
    @MessageField(name = "v7")
    public int customFlagEffect;
    @MessageField(name = "v8")
    public long power;
    @MessageField(name = "v9")
    public int serverId;
    @MessageField(name = "v10")
    public boolean demolish;
    @MessageField(name = "v11")
    public int memberCount;
    @MessageField(name = "v12")
    public boolean dismiss;
    @MessageField(name = "v13")
    public int powerRank;
    @MessageField(name = "v14")
    public long chiefId;

}
