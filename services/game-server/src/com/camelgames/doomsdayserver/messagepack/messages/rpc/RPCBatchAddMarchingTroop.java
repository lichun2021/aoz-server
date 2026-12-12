package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBatchAddMarchingTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCBatchAddMarchingTroop {

    @MessageAction(action = RPCAction.batchAddMarchingTroop)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "d")
        public List<ViewBatchAddMarchingTroop> datas = Lists.newArrayList();
    }

}
