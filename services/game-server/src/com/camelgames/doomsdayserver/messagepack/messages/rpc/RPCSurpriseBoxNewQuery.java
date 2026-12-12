package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurpriseBoxTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSurpriseBoxNewQuery {

    @MessageAction(action = RPCAction.surpriseBoxNewQuery)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.surpriseBoxNewQuery)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewSurpriseBoxTask> tasks = Lists.newArrayList();

        @MessageField(name = "o_g")
        public boolean openGate;

        @MessageField(name = "t_d")
        public String taskDesc;

        @MessageField(name = "r_d")
        public String refreshDesc;

        @MessageField(name = "p_p_t")
        public String popPanelTitle;

        @MessageField(name = "p_p_c")
        public String popPanelContent;

        @MessageField(name = "p_l")
        public String popLink;

        @MessageField(name = "n_r_t")
        public Long nextRefreshTime;
    }
}
