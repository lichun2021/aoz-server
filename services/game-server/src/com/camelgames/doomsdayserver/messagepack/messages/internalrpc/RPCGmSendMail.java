package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RPCGmSendMail {

    @MessageAction(action = RPCAction.gmSendMail, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "aids")
        public List<Long> allianceIds = Lists.newArrayList(); // 联盟ID

        @MessageField(name = "uids")
        public List<Long> userIds = Lists.newArrayList(); // 用户ID

        @MessageField(name = "uns")
        public List<String> userNames = Lists.newArrayList(); // 用户昵称

        @MessageField(name = "s")
        public long sender; // 发件人信息

        @MessageField(name = "lp")
        public Boolean loginPopup; // 登录弹出

        @MessageField(name = "et")
        public Integer expireTime; // 单位为秒

        @MessageField(name = "tm")
        public Map<String, String> titleMap = Maps.newHashMap(); // 标题

        @MessageField(name = "cm")
        public Map<String, String> contentMap = Maps.newHashMap(); // 内容

        @MessageField(name = "rws")
        public List<Integer> rewards = Lists.newArrayList(); // 奖励

        @MessageField(name = "mt")
        public int mailType;
        
        @MessageField(name = "is_pay")
        public boolean isPay;

        @MessageField(name = "back_building")
        public boolean backBuilding;
    }
    @MessageAction(action = RPCAction.gmSendMail, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "result")
        public String result;
    }

}
