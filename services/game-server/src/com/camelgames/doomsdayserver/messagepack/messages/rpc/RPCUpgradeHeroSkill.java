package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCUpgradeHeroSkill {

    @MessageAction(action = RPCAction.upgradeHeroSkill)
    public static class Request extends RequestMessage {
        @MessageField(name = "h", required = true)
        public int heroGid;
        
        @MessageField(name = "s_p",required = true)
        public int skillPos;

        @MessageField(name = "its",required = true)
        public List<Integer> items;
    }
}
