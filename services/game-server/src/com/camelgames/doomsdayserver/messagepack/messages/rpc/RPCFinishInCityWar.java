package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFinishInCityWar {
    @MessageAction(action = RPCAction.finishInCityWar)
    public static class Request extends RequestMessage {
        @MessageField(name = "key")
        public String key; //调用战斗开始API服务器返回的随机key

        @MessageField(name = "s")
        public String summary; //json格式的结果字符串

        @MessageField(name = "ck")
        public String checksum; //用加密算法根据key和summary算出来的checksum
        
    }
    
    @MessageAction(action = RPCAction.finishInCityWar)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c")
        public Integer count; 
        
        @MessageField(name = "clwar_t")
        public Integer cityTDNextStartTime;
        
        @MessageField(name = "r")
        public List<Reward> rewards;
        
        @MessageField(name = "c_l")
        public Integer curLevel; 
        
    }
}
