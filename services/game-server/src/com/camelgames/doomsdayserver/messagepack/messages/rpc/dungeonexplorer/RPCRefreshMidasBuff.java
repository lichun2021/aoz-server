package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHandOfMidasBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewBuffData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRefreshMidasBuff {

    @MessageAction(action = RPCAction.refreshMidasBuff)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public int id;
        @MessageField(name = "x", comments = "格子的x")
        public Integer x;
        @MessageField(name = "y", comments = "格子的y")
        public Integer y;
        @MessageField(name = "t")
        public int type;
    }

    @MessageAction(action = RPCAction.refreshMidasBuff)
    public static class Response extends ResponseMessage {
        @MessageField(name = "buff")
        public List<ViewBuffData> buffDatas;
        @MessageField(name = "c", comments = "下次刷新的花费")
        public int refreshCost;
    }
}
