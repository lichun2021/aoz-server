package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSuperCarnivalWarKickEnemy {

    @MessageAction(action = RPCAction.superCarnivalWarKickEnemy, internal = true, comments = "跨服激战-结束时强制剔除非本服玩家")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war_id", comments = "跨服激战warId")
        public Long warId;
        @MessageField(name = "kick_user_ids", comments = "被剔除的用户ID")
        public List<Long> kickUserIds = Lists.newArrayList();
    }

}
