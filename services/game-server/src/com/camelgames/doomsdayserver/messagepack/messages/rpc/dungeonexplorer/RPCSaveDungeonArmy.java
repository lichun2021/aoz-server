package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

/**
 * @ClassName RPCSaveDungeonArmy
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 保存玩家地牢探索用部队
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/24
 * @Version V1.1.0
 */

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSaveDungeonArmy {

    @MessageAction(action = RPCAction.saveDungeonArmy)
    public static class Request extends RequestMessage {
        @MessageField(name = "soldiers", comments = "玩家的所有部队数据")
        public List<Integer> soldiers;
        @MessageField(name = "f_id", comments = "战机id")
        public Long fighterId;
    }

    @MessageAction(action = RPCAction.saveDungeonArmy)
    public static class Response extends ResponseMessage{

    }
}
