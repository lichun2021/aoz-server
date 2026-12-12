package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCancelMoveAlliBattle;

public class CancelMoveAlliBattleCallback extends AlliBattleCallbackDefaultImpl {

    public static Class<RPCCancelMoveAlliBattle.Response> clazz = RPCCancelMoveAlliBattle.Response.class;

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.message.userId;
    }
}
