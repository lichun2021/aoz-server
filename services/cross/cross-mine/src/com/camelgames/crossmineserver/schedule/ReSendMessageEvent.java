package com.camelgames.crossmineserver.schedule;

import java.util.List;

import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.service.CrossMineMessageService;
import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.camelgames.tools.JsonUtils;

/**
 * 尝试重发消息
 * 
 * @author ocean
 *
 */
public class ReSendMessageEvent extends CrossMineScheduleEvent {

    public ReSendMessageEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            List<Integer> serverIds = CrossMineService.instance.findAllOnlineServerIdsWithMerge();
            CrossMineLoggerService.debug("start server online resend message event! serverid={}", JsonUtils.toString(serverIds));
            if (serverIds.size() > 0) {
                CrossMineMessageService.instance.reSendMessage(serverIds);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
