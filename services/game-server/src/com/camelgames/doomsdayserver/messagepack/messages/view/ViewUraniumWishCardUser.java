package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUraniumWishCardUser extends MessageBase {
    @MessageField(name = "uid")
    public Long userId;
    @MessageField(name = "sid")
    public int serverId;
    @MessageField(name = "cn_sid")
    public Integer cnServerId;
    @MessageField(name = "name")
    public String name;
    @MessageField(name = "a_s_n")
    public String allianceShortName;
    @MessageField(name = "c", comments = "铀矿累计的数量")
    public int count;
}
