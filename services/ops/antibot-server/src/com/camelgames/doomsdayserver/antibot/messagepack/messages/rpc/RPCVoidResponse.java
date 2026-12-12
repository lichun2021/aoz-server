package com.camelgames.doomsdayserver.antibot.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.internalrpc.BaseResponseMessage;

@MessageAction
public class RPCVoidResponse extends BaseResponseMessage {

    int action;

    @Override
    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }
}
