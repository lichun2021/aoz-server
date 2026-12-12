package com.camelgames.doomsdayserver.grouppurchasing.callback;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.cross.client.callbacks.CrossCallbackEvent;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;

public abstract class GroupPurchasingCallbackEvent extends CrossCallbackEvent {

    public void commitToSend(long userId, ResponseMessage resp) {
        WorldMessageManager.instance.send(Lists.newArrayList(userId), resp);

        if (resp.sid != null && resp.sid != 0) {
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(userId, resp.sid);
        }
    }
}
