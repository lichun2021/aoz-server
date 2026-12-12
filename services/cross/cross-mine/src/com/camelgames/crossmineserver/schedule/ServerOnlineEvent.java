package com.camelgames.crossmineserver.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.crossmineserver.service.CrossMineMessageService;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.camelgames.tools.JsonUtils;

/**
 * 尝试重发消息
 * 
 * @author ocean
 *
 */
public class ServerOnlineEvent extends CrossMineScheduleEvent {
    private int serverId;


    public ServerOnlineEvent(int serverId) {
        super(0);
        this.serverId = serverId;
    }

    @Override
    public void exec() {
        List<Integer> serverIds = new ArrayList<>();
        serverIds.add(serverId);
        CrossMineLoggerService.debug("start server online resend message event! serverid={}", JsonUtils.toString(serverIds));
        CrossMineMessageService.instance.reSendMessage(serverIds);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
