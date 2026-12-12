package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCastleUpgrade;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDoCastleUpgradeOp {

    @MessageAction(action = RPCAction.doCastleUpgradeOp)
    public static class Request extends RequestMessage {

        @MessageField(name = "o")
        public Integer opType; // 1:查询 2:领取某一等级奖励

        @MessageField(name = "l")
        public Integer lvl;

    }

    @MessageAction(action = RPCAction.doCastleUpgradeOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "lvls")
        public List<ViewCastleUpgrade> lvls = Lists.newArrayList();

    }

}
