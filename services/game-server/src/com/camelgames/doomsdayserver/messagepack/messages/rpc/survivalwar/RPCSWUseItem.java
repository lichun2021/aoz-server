package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWUseItem {

    @MessageAction(action = RPCAction.swUseItem)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "um")
        public boolean useMojo;
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "c")
        public int count;

        @MessageField(name = "e")
        public String extData;
        
        @MessageField(name = "e2", client = false, comments = "额外参数2")
        public String extData2;
        
        @MessageField(name = "swid", client = false, comments = "地格争夺warId")
        public Long survivalWarId;
        
        @MessageField(name = "t_nid" ,comments = "道具使用目标")
        public Long targetNodeId;
        
        @MessageField(name = "tid", comments = "t_id")
        public Long troopId;
    }

    @MessageAction(action = RPCAction.swUseItem)
    public static class Response extends CrossResponseMessage {
        /**
         * 仅仅是用于客户端显示的字段,不用做其他逻辑
         */
        @MessageField(name = "e")
        public Object extData;
        
        @MessageField(name = "c", client = false)
        public Long legendCoupons;
        @MessageField(name = "ib", client = false)
        public List<Integer> legendItemBuffs;
        @MessageField(name = "inr", client = false)
        public RPCSWUseItem.Request innerReq;
        @MessageField(name = "x", client = false)
        public Integer legendPosX;
        @MessageField(name = "y", client = false)
        public Integer legendPosY;
        @MessageField(name = "un", client = false)
        public String uniqueId;
        @MessageField(name = "ib2", client = false)
        public List<Integer> legendAttackBuffs;
        @MessageField(name = "lcp", client = false)
        public Integer legendCouponsPrice;

        @MessageField(name = "sc", client = false)
        public Long survialCoupons;
        @MessageField(name = "scp", client = false)
        public Integer survialCouponsPrice;
        @MessageField(name = "swsul", client = false)
        public List<Integer> survialWarSpeedUpList;

        @MessageField(name = "rmtaciom", client = false)
        public Boolean recallMarchTroopAndCostItemOrMojo;
        
    }

}
