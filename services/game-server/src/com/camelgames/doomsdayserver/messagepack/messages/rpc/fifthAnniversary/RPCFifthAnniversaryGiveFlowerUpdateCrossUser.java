package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCFifthAnniversaryGiveFlowerUpdateCrossUser {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerUpdateUserInfo)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "u_u")
        public ViewUserSimple updateUser;
    }
}
