package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleAddMarchingTroop;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

public class AlliBattleAddMarchingTroopCallback extends AlliBattleCallbackDefaultImpl {
    public static Class<RPCAlliBattleAddMarchingTroop.Response> clazz = RPCAlliBattleAddMarchingTroop.Response.class;

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.message.userId;
    }

    @Override
    public void commitToSend(CrossResponseMessage resp) {
        LoggerService.debug("AlliBattleAddMarchingTroopCallback-callback users:{}", JsonUtils.toString(resp.users));
        super.commitToSend(resp);
    }
}
