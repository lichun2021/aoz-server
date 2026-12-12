package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.HelpRequestType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHelpRequest extends MessageBase {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "ty")
    public HelpRequestType type;
    @MessageField(name = "bid")
    public Long buildingId;
    @MessageField(name = "bgid")
    public Integer buildingGid;
    @MessageField(name = "blv")
    public Integer buildingLevel;
    @MessageField(name = "tgid")
    public Integer techGid;
    @MessageField(name = "tlv")
    public Integer techLevel;
    @MessageField(name = "tc")
    public Integer totalCount;
    @MessageField(name = "hc")
    public Integer helpedCount;
    @MessageField(name = "uid")
    public Long userId;
    @MessageField(name = "n")
    public String name;
    @MessageField(name = "system_icon")
    public Long systemIcon;
    @MessageField(name = "custom_icon")
    public Long customIcon;

    @MessageField(name = "t")
    public Integer speedTime;

}
