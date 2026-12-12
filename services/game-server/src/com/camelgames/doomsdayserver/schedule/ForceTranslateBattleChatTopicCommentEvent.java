package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCForceTranslateBattleChatComment;
import com.camelgames.doomsdayserver.rpc.impl.BattleChatHandler;

public class ForceTranslateBattleChatTopicCommentEvent extends ScheduleEvent {
    
    private long commentId;
    private UserInfo user;
    
    public ForceTranslateBattleChatTopicCommentEvent(long commentId, UserInfo user) {
        this.commentId = commentId;
        this.user = user;
    }

    @Override
    public void exec() {
        RPCForceTranslateBattleChatComment.Request request = new RPCForceTranslateBattleChatComment.Request();
        request.chatId = commentId;
        BattleChatHandler.routeMsg(user, request);
    }

}
