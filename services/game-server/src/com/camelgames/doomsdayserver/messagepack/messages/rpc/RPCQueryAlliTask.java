package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryAlliTask {

    @MessageAction(action = RPCAction.queryAlliTask)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryAlliTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "alli")
        public ViewAlliance alli;
        @MessageField(name = "r1")
        public List<Reward> reward1 = Lists.newArrayList();
        @MessageField(name = "r2")
        public List<Reward> reward2 = Lists.newArrayList();
        @MessageField(name = "r3")
        public List<Reward> reward3 = Lists.newArrayList();
        @MessageField(name = "s1")
        public int score1;
        @MessageField(name = "s2")
        public int score2;
        @MessageField(name = "c1")
        public int alliCityNum1;
        @MessageField(name = "c2")
        public int alliCityNum2;
        @MessageField(name = "f1")
        public int flagNum1;
        @MessageField(name = "f2")
        public int flagNum2;
    }

}
