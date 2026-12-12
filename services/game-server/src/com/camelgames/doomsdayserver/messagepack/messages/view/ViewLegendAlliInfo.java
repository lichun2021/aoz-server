package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewLegendAlliInfo extends MessageBase {

    @MessageField(name = "v1", client = false)
    public long id;
    @MessageField(name = "v2", client = false)
    public String name;
    @MessageField(name = "v3", client = false)
    public String shortName;
    @MessageField(name = "v4", client = false)
    public int language;
    @MessageField(name = "v5", client = false)
    public String flag;
    @MessageField(name = "v6", client = false)
    public long customFlag;
    @MessageField(name = "v7", client = false)
    public int customFlagEffect;
    @MessageField(name = "v8", client = false)
    public long power;
    @MessageField(name = "v9", client = false)
    public int serverId;
    @MessageField(name = "v10", client = false)
    public boolean demolish;
    @MessageField(name = "v11", client = false)
    public int memberCount;
    @MessageField(name = "v12", client = false)
    public boolean dismiss;
    @MessageField(name = "v13", client = false)
    public List<Long> familys = Lists.newArrayList();

}
