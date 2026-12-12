package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewPopPanelSuit extends MessageBase {
    @MessageField(name = "gid")
    public int gid;
    @MessageField(name = "s_t")
    public int startTime;
    @MessageField(name = "e_t")
    public int endTime;
    @MessageField(name = "jump")
    public int jump;
    @MessageField(name = "t")
    public int type;
    @MessageField(name = "get", comments = "1:已获得此部件")
    public int get;
}
