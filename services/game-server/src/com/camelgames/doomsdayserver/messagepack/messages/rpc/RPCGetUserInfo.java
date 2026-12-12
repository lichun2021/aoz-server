package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBadgeBuff;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetUserInfo {
    @MessageAction(action = RPCAction.getUserInfo)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "id", required = true)
        public long userId;
        
        @MessageField(name = "needxy", client = false, comments = "null,false:不下发xy, true:下发xy")
        public Boolean needXY;


        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getUserInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "vus")
        public ViewUserSimple simple;

        @MessageField(name = "tps")
        public List<ViewTopic> topics = Lists.newArrayList();

        @MessageField(name = "wears")
        public List<Integer> wears = Lists.newArrayList();
        
        @MessageField(name = "ach")
        public List<ViewAchieve> achieves = Lists.newArrayList();

        @MessageField(name = "badges_buffs")
        public List<ViewBadgeBuff> badgeBuffs;
        
        @MessageField(name = "luxury")
        public Integer luxury;
    }

}
