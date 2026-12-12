package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateAlliBattleUserData {

    @MessageAction(action = RPCAction.updateAlliBattleUserData)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.updateAlliBattleUserData)
    public static class Response extends AlliBattleResponseMessage {

        @MessageField(name = "user_data")
        public ViewAlliBattleUpdataUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCUpdateAlliBattleUserData.Request innerReq;

    }

}
