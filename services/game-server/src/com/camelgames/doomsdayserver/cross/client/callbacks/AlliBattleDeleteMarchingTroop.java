package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleDeleteMarchingTroop;

public class AlliBattleDeleteMarchingTroop extends AlliBattleCallbackDefaultImpl {
    public static Class<RPCAlliBattleDeleteMarchingTroop.Response> clazz = RPCAlliBattleDeleteMarchingTroop.Response.class;

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.message.userId;
    }
}
