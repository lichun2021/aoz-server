package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyThumbUp {
    @MessageAction(action = RPCAction.allianceBountyThumbUp)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
        
        @MessageField(name = "uid", comments = "被点赞的玩家的id")
        public long thumbToUserId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyThumbUp)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name="uid", comments="被点赞的用户user_id")
        public Long uid;
        
        @MessageField(name="num", comments="点赞后的总赞数")
        public Integer thumbNumbers;
        
        @MessageField(name = "st", comments = "是否点赞成功，true：成功 false：失败")
        public Boolean status;
    }
}
