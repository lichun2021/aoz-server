package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLuckyDrawReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTakeLuckyDrawActivity {

    @MessageAction(action = RPCAction.takeLuckyDrawActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "um")
        public boolean useMojo; //是否使用钻石购买道具

        @MessageField(name = "c")
        public int costItem; //消耗的道具数量，这个主要是校验用，防止客户端多点的时候向服务器发出多个请求

        @MessageField(name = "s")
        public int step; //本轮已经抽取的次数，初始为0，主要是防连续点击的校验
    }

    @MessageAction(action = RPCAction.takeLuckyDrawActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_item")
        public ViewDrawItem rewardItem;

        //下面的字段都是完成抽奖以后的转盘信息
        @MessageField(name = "items")
        public List<ViewDrawItem> drawItems;

        @MessageField(name = "cost")
        public Reward cost; //当前步骤的消耗

        @MessageField(name = "h_s")
        public Boolean hasSpecial; //大奖是否已经选择

        @MessageField(name = "s_r")
        public List<ViewLuckyDrawReward> specialRewards; //大奖的可选列表，只有在h_s=false的时候才有意义

        @MessageField(name = "need_s_c", comments = "还需n次可解锁第二组自选大奖")
        public Integer needSpecialCount;

        //大奖当前剩余数量的限制，和上面的s_r的下标一一对应，其中，-1表示没有任何限制
        //客户端只有在满足 s_r[i].c <= s_l[i] or s_l[i]==-1 的情况下才能选择对应的大奖
        @MessageField(name = "s_l")
        public List<Integer> specialLimits;
    }

}
