package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSuperCarnivalWarHieronProtect {

    @MessageAction(action = RPCAction.superCarnivalWarHieronProtect, internal = true, comments = "跨服激战-使用联盟守护")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "protect_user_ids", comments = "受保护的用户Id")
        public List<Long> protectUserIds = Lists.newArrayList();
    }

}
