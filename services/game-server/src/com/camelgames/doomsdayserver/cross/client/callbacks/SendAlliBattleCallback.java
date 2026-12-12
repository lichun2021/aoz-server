package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattle;

public class SendAlliBattleCallback extends AlliBattleCallbackDefaultImpl {
    public static Class<RPCSendAlliBattle.Response> clazz = RPCSendAlliBattle.Response.class;

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.message.userId;
    }

}
