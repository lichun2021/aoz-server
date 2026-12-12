package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.cmd.RPCCmdConnectBattleServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossBattleServerTest;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class CrossBattleServerTestCallback extends CrossCallbackEvent {

    public static Class<RPCCrossBattleServerTest.Response> clazz = RPCCrossBattleServerTest.Response.class;

    private RPCCrossBattleServerTest.Response response;

    @Override
    public void exec() {
        System.out.println(response.msg + "    " + response.userId);

        RPCCmdConnectBattleServer.Response resp = new RPCCmdConnectBattleServer.Response();
        resp.msg = "连接战斗服成功";
        resp.success = true;

        WorldMessageManager.instance.send(response.userId, resp);
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCrossBattleServerTest.Response) message;
    }

}
