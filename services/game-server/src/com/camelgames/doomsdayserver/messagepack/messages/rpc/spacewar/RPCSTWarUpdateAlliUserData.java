package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarUpdateAlliUserData {

    @MessageAction(action = RPCAction.STWarUpdateAlliUserData, internal = true)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "va")
        public ViewSpaceAlliInfo viewAlli;

        @MessageField(name = "vu")
        public ViewSpaceUserInfo viewUser;

    }

    @MessageAction(action = RPCAction.STWarUpdateAlliUserData)
    public static class Response extends CrossResponseMessage {

    }

}
