package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceInfo {
    @MessageAction(action = RPCAction.getAllianceInfo)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "id", required = true)
        public long allianceId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "alli")
        public ViewAlliance alliance;

        @MessageField(name = "n_a")
        public Boolean newAgenda;

        @MessageField(name = "o_u")
        public Integer onlineUser;

        @MessageField(name = "a_j_t", comments = "当前查询联盟信息用户加入联盟时间值,int的秒值")
        public Integer joinAllianceTimeInt;

        @MessageField(name="a_h_s", comments = "联盟科研所的状态:false,没有;true,有")
        public Integer alliHieronStatus;
    }
}
