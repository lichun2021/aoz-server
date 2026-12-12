package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSWQueryBattleFieldInfo {
    @MessageAction(action = RPCAction.swQueryBattleFieldInfo)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.swQueryBattleFieldInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_pay_r_tip", client = false, comments = "支付累计宝箱提示")
        public Boolean userPayRewardTip;
        @MessageField(name = "u_pay_r_p", comments = "支付累计宝箱进度")
        public List<Integer> userPayRewardProgress;
    }
}
