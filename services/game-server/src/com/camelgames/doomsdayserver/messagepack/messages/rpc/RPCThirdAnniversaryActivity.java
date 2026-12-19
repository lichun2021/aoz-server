package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.common.ThirdAnniversarySubActConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCThirdAnniversaryActivity {
    
    @MessageAction(action=RPCAction.thirdAnniversaryActivity)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
        
    }
    
    @MessageAction(action=RPCAction.thirdAnniversaryActivity)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "t", comments = "活动标题")
        public String title;
        
        @MessageField(name = "c", comments = "活动描述")
        public String content;
        
        @MessageField(name = "p", comments = "弹窗文本")
        public String pop;
        
        @MessageField(name = "thm", comments = "主题")
        public Integer theme;
        
        @MessageField(name = "sub", comments = "子活动配置")
        public List<ThirdAnniversarySubActConf> subActs;

        @MessageField(name = "anim", comments = "是否播放开场动画(true=未看过需播放, false=已看过)")
        public Boolean showAnimation;

    }
}
