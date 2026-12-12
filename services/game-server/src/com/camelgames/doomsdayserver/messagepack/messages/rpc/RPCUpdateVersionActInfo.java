package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
/**
 * 活动配置
 * 
 * 
 * @author liming
 * @date   2022-05-05 19:05
 */
public class RPCUpdateVersionActInfo {

    @MessageAction(action = RPCAction.updateVersionActInfo)
    public static class Request extends RequestMessage {
        
    }
    
    @MessageAction(action = RPCAction.updateVersionActInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_list")
        public List<Reward> rewardList;
        @MessageField(name = "c")
        public String content;
    }
}
