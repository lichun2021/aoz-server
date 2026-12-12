package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBet;
import com.google.common.collect.Lists;

public class RPCEWQueryBet {

    @MessageAction(action = RPCAction.ewQueryBet, comments = "新远征-查询下注")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQueryBet)
    public static class Response extends ResponseMessage {

        @MessageField(name = "wt")
        public int warType;// dt=0:当前没有下注信息 1:初赛 2:决赛

        @MessageField(name = "bets")
        public List<ViewEWBet> bets = Lists.newArrayList();

        @MessageField(name = "tl")
        public int timeLeft; // >0下注倒计时 0:下注时间已经结束

    }

}
