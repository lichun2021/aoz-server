package com.camelgames.robot.player.reqmsg;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class ServerTcpMsg extends PlayerReq {
    public final ResponseMessage msg;

    public ServerTcpMsg(ResponseMessage msg) {
        this.msg = msg;
    }
}
