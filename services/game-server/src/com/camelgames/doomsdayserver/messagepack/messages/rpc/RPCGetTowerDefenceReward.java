package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTowerDefenceLevel;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetTowerDefenceReward {

    @MessageAction(action = RPCAction.getTowerDefenceReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "lv")
        public int level;
    }

    @MessageAction(action = RPCAction.getTowerDefenceReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
        
        @MessageField(name = "info")
        public ViewTowerDefenceLevel levelInfo;
    }

}
