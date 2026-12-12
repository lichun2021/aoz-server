package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceAgenda;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateAllianceAgenda {

    @MessageAction(action = RPCAction.updateAllianceAgenda)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long id;

        @MessageField(name = "ti")
        public String title;

        @MessageField(name = "c")
        public String content;

        @MessageField(name = "t")
        public Integer time;

        @MessageField(name = "n_off")
        public Boolean needOfflineMsg; //是否需要离线消息
    }

    @MessageAction(action = RPCAction.updateAllianceAgenda)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewAllianceAgenda> items; //自动审核通过则返回更新完后当前所有的联盟日程，不通过则返回原日程
        
        @MessageField(name = "st")
        public Boolean status; // true:自动审核通过，可更新 false:被拦截，需进一步人工审核
    }

}
