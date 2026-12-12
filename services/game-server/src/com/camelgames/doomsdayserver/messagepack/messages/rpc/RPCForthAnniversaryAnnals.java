package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAnnalsItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCForthAnniversaryAnnals {

    @MessageAction(action = RPCAction.forthAnniversaryReport)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.forthAnniversaryReport)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_a_i_l")
        public List<ViewAnnalsItem> viewAnnalsItemList;
        @MessageField(name = "s")
        public int state;
        @MessageField(name = "share_s_conf", comments = "首次分享年报可获得的积分")
        public int shareScoreConf;
    }
}
