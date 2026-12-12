package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDateZombiePet {
    @MessageAction(action = RPCAction.dateZombiePet)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", required = true)
        public Integer gid;//petGid
        
        @MessageField(name = "d_gid")
        public Integer dateGid;
        
    }
    
    @MessageAction(action = RPCAction.dateZombiePet)
    public static class Response extends ResponseMessage {
        @MessageField(name = "m_d_r")
        public Reward maxDateReward;
        
    }
}
