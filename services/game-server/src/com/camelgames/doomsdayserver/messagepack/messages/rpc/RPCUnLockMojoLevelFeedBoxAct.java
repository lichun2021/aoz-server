package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserFeedBoxAct;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUnLockMojoLevelFeedBoxAct {

    @MessageAction(action = RPCAction.unlockMojoLevelFeedBoxAct, comments = "培养宝箱解锁付费奖励")
    public static class Request extends RequestMessage {
        @MessageField(name = "unlock_mojo_level")
        public int unlockMojoLevel;
    }

    @MessageAction(action = RPCAction.unlockMojoLevelFeedBoxAct)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_act_data")
        public ViewUserFeedBoxAct userActivityDatat;
        @MessageField(name = "rewards")
        public List<Reward> rewards;
    }
}
