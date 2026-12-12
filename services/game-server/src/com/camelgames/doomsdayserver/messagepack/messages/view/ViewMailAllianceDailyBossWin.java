package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMailAllianceDailyBossWin extends MessageBase {
    @MessageField(name = "id")
    public Integer index;
    
    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "users")
    public List<ViewUserSimple> users;
}
