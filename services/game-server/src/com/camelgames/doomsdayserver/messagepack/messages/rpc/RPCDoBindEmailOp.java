package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDoBindEmailOp {

    @MessageAction(action = RPCAction.doBindEmailOp, comments = "绑定邮箱")
    public static class Request extends RequestMessage {

        @MessageField(name = "o_t", comments = "0:查询 1:绑定 2:解绑 3:领奖")
        public Integer opType; // 0:查询 1:绑定 2:解绑 3:领奖

        @MessageField(name = "e_a", comments = "邮箱地址")
        public String emailAddr;

    }

    @MessageAction(action = RPCAction.doBindEmailOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s", comments = "0:未绑定 1:已发送绑定邮件 2:已经绑定 3:已发送解绑邮件")
        public Integer status; // 0:未绑定 1:已发送绑定邮件 2:已经绑定 3:已发送解绑邮件

        @MessageField(name = "tl", comments = "当status=1(已经发送绑定邮件)的时候表示下一次可以重新发送绑定邮件的倒计时，当status=3的时候表示下一次可以重新发送解绑邮件的倒计时")
        public Integer timeLeft;

        @MessageField(name = "e_a", comments = "绑定邮件成功以后的地址")
        public String emailAddr;

        @MessageField(name = "efr", comments = "第一次绑定邮箱的奖励")
        public List<Reward> emailFirstReward;

        @MessageField(name = "emn", comments = "同一个邮箱在一个服务器被绑定的最大次数")
        public Integer emailMaxNum;

        @MessageField(name = "ebcd", comments = "绑定或者解绑的发送邮件CD")
        public Integer emailBindCD;

        @MessageField(name = "eacd", comments = "绑定/解绑链接有效期")
        public Integer emailActiveCD;

        @MessageField(name = "sfr")
        public List<Reward> showFirstReward;

    }

}
