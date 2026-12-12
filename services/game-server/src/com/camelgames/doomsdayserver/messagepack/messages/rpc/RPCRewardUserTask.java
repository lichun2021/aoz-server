package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRewardUserTask {

    @MessageAction(action = RPCAction.rewardUserTask)
    public static class Request extends RequestMessage {
        /**
         * 任务ID
         */
        @MessageField(name = "gid")
        public int gid;
    }

    @MessageAction(action = RPCAction.rewardUserTask)
    public static class Response extends ResponseMessage {

        /**
         * 领取奖励是否成功
         */
        @MessageField(name = "success")
        public boolean success;

        /**
         * 领取奖励后，玩家道具的数量
         */
        @MessageField(name = "items")
        public List<Reward> items = new ArrayList<Reward>();

    }

}
