package com.camelgames.doomsdayserver.messagepack.messages.rpc.test;

import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTestGetConf {

    @MessageAction(action = RPCAction.testGetConf)
    public static class Request extends RequestMessage {
        @MessageField(name = "confName")
        public String confName;
    }

    @MessageAction(action = RPCAction.testGetConf)
    public static class Response extends ResponseMessage {
        @MessageField(name = "conf")
        public Conf conf;

        @MessageField(name = "conf_map")
        public Map<String, Object> dataMap;
    }
}
