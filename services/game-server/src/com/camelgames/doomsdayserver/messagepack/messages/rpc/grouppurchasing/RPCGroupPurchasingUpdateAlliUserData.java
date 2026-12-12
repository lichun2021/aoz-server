package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGroupPurchasingUpdateAlliUserData {
    @MessageAction(action = RPCAction.groupPurchasingUpdateAlliUserData)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "vu", client = false)
        public ViewLegendUserInfo viewUser;
    }
}
