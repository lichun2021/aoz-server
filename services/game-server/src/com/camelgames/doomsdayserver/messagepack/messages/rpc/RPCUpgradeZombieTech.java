package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpgradeZombieTech {

    @MessageAction(action = RPCAction.upgradeZombieTech)
    public static class Request extends RequestMessage {
        /**
         * 需要升级的科技GID
         */
        @MessageField(name = "gid")
        public Integer gid;
        /**
         * 升级后的等级
         */
        @MessageField(name = "lvl")
        public Integer level;
    }

}
