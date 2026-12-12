package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.camelgames.doomsdayserver.cross.AlliBattleWatcherManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBarrageAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;

public class BarrageAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCBarrageAlliBattle.Response> clazz = RPCBarrageAlliBattle.Response.class;

    private RPCBarrageAlliBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCBarrageAlliBattle.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCBarrageAlliBattle-res:" + response);
        }
        if (this.response.success && this.response.texts.size() > 0) {
            List<String> newTexts = Lists.newArrayList();
            for (String oldText : this.response.texts) {
                String newText = BadWordManager.instance.removeInvalidWords(oldText);
                newTexts.add(newText);
            }
            this.response.texts = newTexts;
            Set<Long> watchers = AlliBattleWatcherManager.findWatchers(this.response.warId);
            for (long userId : watchers) {
                WorldMessageManager.instance.send(userId, this.response);
            }
            UserRequestSidTimeoutManager.instance.removeByUserAndSid(response.userId, response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
