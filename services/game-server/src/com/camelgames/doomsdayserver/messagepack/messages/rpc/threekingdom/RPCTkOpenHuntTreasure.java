package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom.HuntTreasureExchangeDataMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTkOpenHuntTreasure {
    @MessageAction(action = RPCAction.tkOpenHuntTreasure)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.tkOpenHuntTreasure)
    public static class Response extends ResponseMessage {

        @MessageField(name = "i_o", comments = "是否已经开启")
        public Integer isOpen;

        @MessageField(name = "c_i_s", comments = "顺序ID,gid,level,cut,用户打开了isOpen值后此字段里面的对象信息的gid为空,表示此格子是不可以未翻开格子")
        public List<HuntTreasureDataMessage> cellItems;

        @MessageField(name = "e_d_s", comments = "兑换数量数据")
        public List<HuntTreasureExchangeDataMessage> exchangeDatas;


    }
}
