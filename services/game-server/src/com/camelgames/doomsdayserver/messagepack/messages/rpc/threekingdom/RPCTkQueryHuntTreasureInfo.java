package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureExchangeDataMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTkQueryHuntTreasureInfo {
    @MessageAction(action = RPCAction.tkQueryHuntTreasureInfo)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.tkQueryHuntTreasureInfo)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "i_o", comments = "是否已经开启")
        public Integer isOpen;

        @MessageField(name = "c_i_s", comments = "顺序ID,gid,level,cut")
        public List<HuntTreasureDataMessage> cellItems;

        @MessageField(name = "e_d_s", comments = "兑换数量数据")
        public List<HuntTreasureExchangeDataMessage> exchangeDatas;

        @MessageField(name = "k_n", comments = "玩家当前的钥匙数")
        public Integer keyNum;

        @MessageField(name = "n_u", comments = "兑换需要的消耗道具(钥匙)个数")
        public Integer eachCellNeedNum;

        @MessageField(name = "c_b", comments = "是不是能支付购买钥匙,是不是能支付购买钥匙")
        public Boolean canBuy;

        @MessageField(name="s_r", comments = "超级大奖物品")
        public Reward superReward;
    }
}
