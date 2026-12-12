package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRealmExciteBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRealmExciteTaskGroup;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryRealmExciteInfo {

    @MessageAction(action = RPCAction.queryRealmExciteInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryRealmExciteInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "u_s")
        public Long userScore;

        @MessageField(name = "u_r")
        public Integer userRank;

        @MessageField(name = "a_s")
        public Long alliScore;

        @MessageField(name = "a_r")
        public Integer alliRank;

        @MessageField(name = "d")
        public String desc;

        @MessageField(name = "boxes")
        public List<ViewRealmExciteBox> boxes = Lists.newArrayList();

        @MessageField(name = "t_g")
        public List<ViewRealmExciteTaskGroup> taskGroups = Lists.newArrayList();

        @MessageField(name = "m_c")
        public Long minContribute;

        @MessageField(name = "c_c")
        public Long curContribute;

    }

}
