package com.camelgames.doomsdayserver.messagepack.messages.view.teamracing;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTeamRacingBroadcast extends MessageBase {
    @MessageField(name = "sid", comments = "服务器Id")
    public int sid;

    @MessageField(name = "u_n", comments = "用户名")
    public String userName;

}
