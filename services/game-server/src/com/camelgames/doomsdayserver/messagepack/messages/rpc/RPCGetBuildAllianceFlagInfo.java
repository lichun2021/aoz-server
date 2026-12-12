package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetBuildAllianceFlagInfo {
    @MessageAction(action = RPCAction.getBuildAllianceFlagInfo)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getBuildAllianceFlagInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "flag_c")
        public int flag_c;
        @MessageField(name = "s")
        public long score;
        @MessageField(name = "alli_city_exist")
        public int allianceCityExist;
    }
}
