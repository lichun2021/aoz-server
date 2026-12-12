package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCOpenLandFight {

    @MessageAction(action = RPCAction.openLandFight)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "battle")
        public BattleData battle;

        @MessageField(name = "w")
        public boolean win;

        @MessageField(name = "op")
        public List<Integer> operations;

        @MessageField(name = "fc")
        public Integer frameCount;

    }

    @MessageAction(action = RPCAction.openLandFight)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "win")
        public boolean win;

    }

}
