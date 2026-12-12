package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBattleFight {

    @MessageAction(action = RPCAction.battleFight, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "battleData", required = true)
        public BattleData battleData;
        @MessageField(name = "fightTime")
        public Integer fightTime;

        @MessageField(name = "operations")
        public List<Integer> operations;

        @MessageField(name = "debugScore", comments = "是否在结果中返回调试用的score数据")
        public Boolean debugScore;

    }

    @MessageAction(action = RPCAction.battleFight, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "battleData")
        public BattleData battleData;
        @MessageField(name = "finalBattleData")
        public BattleData finalBattleData;
        @MessageField(name = "totalTime")
        public Integer totalTime;

        @MessageField(name = "pveAttackWin")
        public Boolean pveAttackWin;

        @MessageField(name = "frameCount")
        public Integer frameCount;

        @MessageField(name = "scoresStr", comments = "finalBattleData.scores字符串版本，用于确认score不同是msgpack不同还是真的计算不同")
        public String scoreStr;

    }
}
