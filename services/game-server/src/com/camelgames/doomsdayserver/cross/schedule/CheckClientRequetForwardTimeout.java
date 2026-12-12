package com.camelgames.doomsdayserver.cross.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager.RequestSidKey;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager.RequestTimeEntry;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class CheckClientRequetForwardTimeout extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            long expiredTime = Time.nowLong() - Time.Second;
            Map<RequestSidKey, RequestTimeEntry> retMap = UserRequestSidTimeoutManager.instance.getRequestBeforeTime(expiredTime);
            for (RequestSidKey key : retMap.keySet()) {
                RequestTimeEntry entry = retMap.get(key);
                long time = entry.time;
                long userId = key.getUserId();
                int sid = key.getSid();
                int action = entry.action;

                RequestTimeEntry oldEntry = UserRequestSidTimeoutManager.instance.removeByKey(key);
                if (oldEntry != null) {
                    ResponseMessage msg = AlliBattleService.instance.getTcpForwardErrorResponse(sid, action, time, RPCErrorType.ErrorDataError);
                    WorldMessageManager.instance.send(userId, msg);
                    LoggerService.debug("ClientRequetForwardTimeout msg!user={}, sid={}, action={}", userId, sid, action);
                }
            }

        } catch (Exception e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
