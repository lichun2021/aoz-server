package com.camelgames.doomsdayserver.messagepack.messages.rpc.cumulativelogin;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.cumulativelogin.ActivityCumulativeLoginRuleMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

/**
 * @Title: RPCQueryCumulativeLoginActivity
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryCumulativeLoginActivity.java
 * @Description: 请求查询累积登录状态
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-06-30
 */
public class RpcQueryCumulativeLoginActivity {
    @MessageAction(action = RPCAction.queryCumulativeLoginConf)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryCumulativeLoginConf)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rs", comments = "活动规则内容，是rule消息的列表，共28条")
        public List<ActivityCumulativeLoginRuleMessage> ruleList;

        @MessageField(name = "days", comments = "玩家累积登录的天数，整数-数值在1~28")
        public Integer days;

        @MessageField(name = "rwds", comments = "玩家当日的领取状态，True为可领取，False为不可领取，规则中的其他的天数均为不可领取")
        public Boolean rewardState;

        @MessageField(name = "dsc", comments = "活动的描述，按照玩家的具体归属语言执行发送")
        public String desc;

        @MessageField(name = "an", comments = "活动的名称，依赖玩家归属语言获取")
        public String activityName;

    }

}
