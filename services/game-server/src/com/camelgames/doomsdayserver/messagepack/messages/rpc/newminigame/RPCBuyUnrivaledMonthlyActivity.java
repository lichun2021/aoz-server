package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCount;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCBuyUnrivaledMonthlyActivity {

    @MessageAction(action = RPCAction.buyUnrivaledMonthlyActivity)
    public static class Request extends RequestMessage {

        @MessageField(name = "t", comments = "1:购买第四个位置 2:购买挑战次数 3:购买道具")
        public Integer type;

        @MessageField(name = "gid", comments = "道具gid")
        public Integer gid;

        @MessageField(name = "u_g", comments = "使用黄金")
        public Boolean useGold;
    }

    @MessageAction(action = RPCAction.buyUnrivaledMonthlyActivity)
    public static class Response extends ResponseMessage {

        @MessageField(name = "i_h_u")
        public Boolean isHeroUnlock;

        @MessageField(name = "v_c")
        public ViewUnrivaledMonthlyActivityCount viewCount;

        @MessageField(name = "ts")
        public List<Integer> tips;
    }
}
