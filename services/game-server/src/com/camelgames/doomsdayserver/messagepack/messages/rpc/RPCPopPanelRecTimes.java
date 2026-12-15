package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelActivity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelSuitAct;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCPopPanelRecTimes {

    @MessageAction(action = RPCAction.popPanelRecTimes)
    public static class Request extends RequestMessage {
        @MessageField(name = "c", comments = "是否点击活动列表")
        public boolean click = false;
        @MessageField(name = "t", comments = "活动类型")
        public Integer type;

        @MessageField(name = "aid", comments = "活动ID (1.3.885)")
        public Long activityId;
    }
    
    @MessageAction(action = RPCAction.popPanelRecTimes)
    public static class Response extends ResponseMessage {
        @MessageField(name= "pop_panel_list", comments="可能会有多个弹板")
        public List<ViewPopPanelActivity> popPanelList = Lists.newArrayList();
    }
}
