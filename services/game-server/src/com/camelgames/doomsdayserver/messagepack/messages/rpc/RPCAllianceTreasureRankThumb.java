package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceTreasureRankThumb {
    @MessageAction(action = RPCAction.allianceTreasureThumb)
    public static class Request extends RequestMessage {
        @MessageField(name="tid", comments="被点赞用户的user_id")
        public Long thumbUserId;
    }
    
    @MessageAction(action = RPCAction.allianceTreasureThumb)
    public static class Response extends ResponseMessage {
        @MessageField(name="uid", comments="被点赞的用户user_id")
        public Long userId;
        
        @MessageField(name="num", comments="点赞后的总赞数")
        public Integer thumbNumbers;
        
        @MessageField(name = "st", comments = "是否点赞成功，true：成功 false：失败")
        public Boolean status;
    }
}
