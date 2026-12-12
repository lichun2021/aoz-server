package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDoFirstPayOp {

    @MessageAction(action = RPCAction.doFirstPayOp)
    public static class Request extends RequestMessage {

        @MessageField(name = "o")
        public Integer opType; // 1:查询 2:领取首充 3:领取大月卡 4:领取小月卡

    }

    @MessageAction(action = RPCAction.doFirstPayOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "m")
        public Integer mojo;

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

        @MessageField(name = "s")
        public Integer status; // 1:不可以领奖 2:可以领奖 3:已经领奖

        @MessageField(name = "m_r")
        public List<Reward> monthCardRewards = Lists.newArrayList();

        @MessageField(name = "m_s")
        public Integer monthCardStatus;// 1:不可以领奖 2:可以领奖 3:已经领奖

        @MessageField(name = "f_r")
        public List<Reward> fadeCardRewards = Lists.newArrayList();

        @MessageField(name = "f_s")
        public Integer fadeCardStatus; // 1:不可以领奖 2:可以领奖 3:已经领奖
        
        @MessageField(name = "m_c_sm")
        public Integer monthCardShowMojo;
        
        
        @MessageField(name = "f_c_sm")
        public Integer fadeCardShowMojo;
        
        

    }

}
