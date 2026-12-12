package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHandOfMidasBuyItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

/**
 * @Title: RPCHandOfMidasInfo
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCHandOfMidasInfo.java
 * @Description: 点金手商品信息
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-01-15
 */
public class RPCHandOfMidasInfo {

    @MessageAction(action = RPCAction.handOfMidasInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.handOfMidasInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewHandOfMidasBuyItem> items = Lists.newArrayList();
    }

}
