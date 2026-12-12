package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuildActivityUpdateUserInfo {
    @MessageAction(action = RPCAction.buildActivityUpdateUserInfo)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "n")
        public String name;
        @MessageField(name = "sys_i")
        public long systemIcon;
        @MessageField(name = "cus_i")
        public long customIcon;
        @MessageField(name = "sid")
        public int serverId;
        @MessageField(name = "ib")
        public int iconBox;
        @MessageField(name = "a_n")
        public String allianceName;
        @MessageField(name = "a_s_n")
        public String allianceShortName;
    }
}
