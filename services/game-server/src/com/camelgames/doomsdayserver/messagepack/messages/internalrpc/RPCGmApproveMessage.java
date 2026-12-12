package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmApproveMessage {
    @MessageAction(action = RPCAction.gmApproveMessage, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "success_list")
        public List<Long> successList = Lists.newArrayList();

        @MessageField(name = "fail_list")
        public List<Long> failList = Lists.newArrayList();

        @MessageField(name = "ty")
        public Integer type; // 1:个人签名 2:联盟宣言 3：联盟日程
        /*
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "user_id")
        public Long userId;
        
        @MessageField(name = "audit_type")
        public Integer auditType; // 1:个人签名 2:联盟宣言 3：联盟日程
        
        @MessageField(name = "send_time")
        public Integer sendTime;
        
        @MessageField(name = "content_str")
        public String contentStr;     
        
        @MessageField(name = "language")
        public Integer language;
        
        @MessageField(name = "announcement")
        public String announcement;
        
        @MessageField(name = "name")
        public String name;
        
        @MessageField(name = "short_name")
        public String shortName;
        
        @MessageField(name = "need_verify")
        public Boolean needVerify;
        
        @MessageField(name = "min_power")
        public Long minPower;
        
        @MessageField(name = "min_user_level")
        public Integer minUserLevel;
        
        @MessageField(name = "min_city_level")
        public Integer minCityLevel;
        
        @MessageField(name = "request_id")
        public Integer requestId;
        
        @MessageField(name = "create") // 0:create 1:update
        public Integer create;
        
        @MessageField(name = "title")
        public String title;
        
        @MessageField(name = "request_time")
        public Integer requestTime;
        
        @MessageField(name = "need_offline_msg")
        public Boolean needOfflineMsg;
        
        @MessageField(name = "alliance_id")
        public Long allianceId;
        */
    }
}
