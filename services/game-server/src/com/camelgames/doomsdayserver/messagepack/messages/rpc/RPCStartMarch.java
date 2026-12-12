package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCStartMarch {
    @MessageAction(action = RPCAction.startMarch)
    public static class Request extends RequestMessage {
        @MessageField(name = "cate", required = true)
        public Integer cate;
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;
        @MessageField(name = "f_id")
        public Long fighterId;
        @MessageField(name = "goods")
        public List<Integer> goods;
        @MessageField(name = "to_x", required = true)
        public int toX;
        @MessageField(name = "to_y", required = true)
        public int toY;
        @MessageField(name = "r_d")
        public Integer rallyDuration;
        @MessageField(name = "r_tid")
        public Long rallyLeaderTroopId;
        @MessageField(name = "i_p")
        public Boolean portalAttack;
        @MessageField(name = "rkg")
        public Integer remKillGid; // 个人遗迹大关卡gid
        @MessageField(name = "rklv")
        public Integer remKillLevel; //个人遗迹小关编号，从0开始

        @MessageField(name = "ore_lv")
        public Integer highEnergeOreLevel; //高能矿石的等级

        @MessageField(name = "c")
        public Integer count; //攻击次数，现在只用在遗迹里面
        
        @MessageField(name = "u_c_1")
        public Long to_dest;
        
        @MessageField(name = "akmi", comments = "自动打怪队列id")
        public Integer automaticKillMonsterIndex; // 自动打怪队列id
        
        @MessageField(name = "item_gid", comments = "使用道具，暂时只有吃鸡活动使用")
        public List<Integer> itemGids;
    }
}
