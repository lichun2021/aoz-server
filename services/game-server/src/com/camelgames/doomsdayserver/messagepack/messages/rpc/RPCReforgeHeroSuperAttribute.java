package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperAttribute;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCReforgeHeroSuperAttribute {
    @MessageAction(action = RPCAction.reforgeHeroSuperAttribute)
    public static class Request extends RequestMessage {
        @MessageField(name="h", comments="英雄的gid")
        public Integer heroGid;
        
        @MessageField(name="pos", comments="对每条属性，是否需要保留,保留=true,重铸=false,list长度为英雄当前的属性条数")
        public List<Boolean> reforge;
    }
    
    @MessageAction(action = RPCAction.reforgeHeroSuperAttribute)
    public static class Response extends ResponseMessage {
        @MessageField(name="a", comments="重铸后的属性")
        public List<ViewSuperAttribute> attributes;
        @MessageField(name="r", comments = "返还的材料")
        public List<Reward> rewardList;
    }
}
