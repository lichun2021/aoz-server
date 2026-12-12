package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCForceTranslateBattleChatTopic;
import com.camelgames.doomsdayserver.rpc.impl.BattleChatHandler;

public class ForceTranslateBattleChatTopicEvent extends ScheduleEvent {

    private long topicId;
    private UserInfo user;
    
    public ForceTranslateBattleChatTopicEvent(long topicId, UserInfo user) {
        this.topicId = topicId;
        this.user = user;
    }
    
    @Override
    public void exec() {
        RPCForceTranslateBattleChatTopic.Request request = new RPCForceTranslateBattleChatTopic.Request();
        request.chatId = topicId;
        BattleChatHandler.routeMsg(user, request);
    }

}
