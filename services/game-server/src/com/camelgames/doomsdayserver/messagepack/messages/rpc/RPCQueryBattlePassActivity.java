package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBattlePassReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBattlePassTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryBattlePassActivity {

    @MessageAction(action = RPCAction.queryBattlePassActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "id") //活动的id
        public long id;

    }

    @MessageAction(action = RPCAction.queryBattlePassActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s") //玩家积分
        public Integer score;

        @MessageField(name = "s_p") //购买1积分需要的黄金价格
        public Integer scorePrice;

        @MessageField(name = "b_p") //玩家是否购买了battle_pass
        public boolean battlePass;

        @MessageField(name = "c_g") //打开宝箱的道具的gid
        public Integer chestGid;

        @MessageField(name = "task")
        public List<ViewBattlePassTask> tasks; // 任务当前进度

        @MessageField(name = "t_r")
        public List<ViewBattlePassReward> tierRewards; // 任务当前进度
        
        @MessageField(name = "s_s_r")
        public List<Reward> specialShowIcon;
        
        @MessageField(name = "b_c_s")
        public List<Reward> boxContentShow;
        
        @MessageField(name = "w", comments="奖励的权重")
        public List<Integer> weights;
        
        @MessageField(name = "t")
        public Integer theme;

        @MessageField(name = "q_d")
        public Integer addQueueDay;

    }

}
