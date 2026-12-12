package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyNodeUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarNodeRetreat {
    @MessageAction(action = RPCAction.valleyWarNodeRetreat, comments = "节点撤军")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "n", comments = "防守的位置标识")
        public int nodeId;

        @MessageField(name = "act_id", client = false)
        public Long actId;

        @MessageField(name = "alli_id", client = false, comments = "联盟id")
        public Long alliId;

        @MessageField(name = "chief", client = false, comments = "true:是盟主")
        public boolean chief;

    }

    @MessageAction(action = RPCAction.valleyWarNodeRetreat)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCValleyWarNodeRetreat.Request innerReq;

        @MessageField(name = "n_i", comments = "防守数据")
        public List<ViewValleyNodeUserInfo> nodeInfo = Lists.newArrayList();

        @MessageField(name = "n_u_i", comments = "节点玩家id")
        public Long nodeUserId;

        @MessageField(name = "n_u_u_i", comments = "节点玩家id", client = false)
        public Long nodeUseUserId;

        @MessageField(name = "n_i_i", comments = "道具buff", client = false)
        public int nodeItemId;

        @MessageField(name = "n_i_l", comments = "道具等级", client = false)
        public int nodeItemLevel;

    }
}
