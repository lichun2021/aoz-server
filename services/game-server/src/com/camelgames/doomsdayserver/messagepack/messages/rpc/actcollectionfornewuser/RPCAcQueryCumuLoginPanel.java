package com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewCumuLoginRuleConf;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCAcQueryCumuLoginPanel {

    @MessageAction(action = RPCAction.acQueryCumuLoginPanel, comments = "黑五累登-查看主面板req")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.acQueryCumuLoginPanel, comments = "黑五暴击-查看主面板repo")
    public static class Response extends ResponseMessage {

        @MessageField(name = "buy_status", comments = "用户购买的状态, 0:未购买,1:已经购买")
        public int buyStatus;

        @MessageField(name = "f_status", comments = "免费领奖的状态, 1:可领取,2:已经领取")
        public int takeFreeRwdStatus;

        @MessageField(name = "c_status", comments = "用户累登记录领取状态(付费后的每天领取状态),:可领取,2:已经领取")
        public int takeCumuRwdStatus;

        @MessageField(name = "c_days", comments = "付费后的领取累登的天数,仅当购买状态有1时有此值")
        public int cumuDays;

        @MessageField(name = "buy_end_second", comments = "购买结束时间:秒,小于等于0时不需要显示此数据")
        public int endBuySecond;

        @MessageField(name = "buy_end_str", comments = "购买结束时间字串")
        public String endBuyTimeStr;

        @MessageField(name = "take_end_str", comments = "领奖结束时间字串")
        public String endTakeTimeStr;

        @MessageField(name = "r_c_s", comments = "配置规则列表")
        public List<ViewCumuLoginRuleConf> cumuRuleConfs;

        @MessageField(name="r_s",comments = "剩余当前领免费奖励的秒数(从领取后到下一个自然日的00:00:00的差值秒数")
        public Integer remainTakeFreeRwdSeconds;

    }
}
