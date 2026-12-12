package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class RPCBatchUpdateSpeedUpAllianceBattleTroop {

    @MessageAction(action = RPCAction.batchUpdateSpeedUpAllianceBattleTroop)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "d")
        public List<ViewUpdateSpeedUpAllianceBattleTroop> datas = Lists.newArrayList();

        public Set<Long> batchUpdateUserIds = Sets.newHashSet();
    }

}
