package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewBattlePassTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryNewBattlePassActivity {

    @MessageAction(action = RPCAction.queryNewBattlePassActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "id") //活动的id
        public long id;

    }

    @MessageAction(action = RPCAction.queryNewBattlePassActivity)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "n_b_p") //玩家是否购买了new_battle_pass
        public boolean newBattlePass;

        @MessageField(name = "task")
        public List<ViewNewBattlePassTask> tasks; // 任务当前进度

        @MessageField(name = "notify") //是否需要弹出高阶奖励说明弹窗
        public Boolean needNotify;
        
    }

}
