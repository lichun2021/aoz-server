package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCShareCrossMine {

    @MessageAction(action = RPCAction.shareCrossMine)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", comments = "铀矿节点id")
        public long nodeId;

        @MessageField(name = "lv", comments = "铀矿的等级")
        public int level;

        @MessageField(name = "d", comments = "玩家的名字描述，格式是 (serverId)(allianceName)name ,如果为空表示没有人占领")
        public String desc;

        @MessageField(name = "m_c", comments = "已经采矿的数量,空矿不需要传")
        public int miningCount;
    }

}
