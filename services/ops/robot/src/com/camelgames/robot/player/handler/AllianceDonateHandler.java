package com.camelgames.robot.player.handler;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDonate;
import com.camelgames.robot.msg.MsgHandler;
import com.camelgames.robot.player.PlayerActor;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.player.reqmsg.AllianceDonate;
import com.camelgames.robot.player.rspmsg.QueryPlayerInfoRsp;

public class AllianceDonateHandler implements MsgHandler<PlayerActor, AllianceDonate> {

    @Override
    public void handle(PlayerActor related, AllianceDonate recved) throws Exception {
        PlayerInfo player = related.getPlayer();
        doAllianceDonate(player);
        recved.replyTo.tell(new QueryPlayerInfoRsp(player));
    }

    private void doAllianceDonate(PlayerInfo player) {
        RPCDonate.Request request = new RPCDonate.Request();
        request.useMojo = true;
        request.gid = 83886134;
        request.count = 1;
        player.getTcp().sendMessage(null, request);
        player.log("send RPCDonate.Request");
        System.out.println("send RPCDonate.Request player : " + player.getId());
    }
}
