package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @ClassName RPCCureArmy
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 治疗地牢的伤兵
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/8/28
 * @Version V1.1.0
 */
public class RPCCureArmy {
    @MessageAction(action = RPCAction.cureDungeonArmy)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.cureDungeonArmy)
    public static class Response extends ResponseMessage {

        @MessageField(name="ls", comments = "当前存活兵种情况")
        public List<Integer> livingSoldiers;

        @MessageField(name="wd", comments = "受伤兵种情况")
        public List<Integer> woundSoldiers;
    }
}
