package com.camelgames.doomsdayserver.cross.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager.RequestSidKey;
import com.camelgames.doomsdayserver.cross.UserRequestSidTimeoutManager.RequestTimeEntry;
import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;

public class CrossServerMaintainEvent extends ScheduleEvent {
    long maintainTime;
    long serverId;

    public CrossServerMaintainEvent(long maintainTime, long battleServerId) {
        this.maintainTime = maintainTime;
        this.serverId = battleServerId;
    }

    @Override
    public void exec() {
        Map<RequestSidKey, RequestTimeEntry> expiredData = UserRequestSidTimeoutManager.instance.getRequestBeforeTime(maintainTime);
        for (RequestSidKey key : expiredData.keySet()) {
            RequestTimeEntry entry = expiredData.get(key);
            long entryBattleServer = entry.serverId;
            if (entryBattleServer == this.serverId) {
                RequestTimeEntry oldEntry = UserRequestSidTimeoutManager.instance.removeByKey(key);
                if (oldEntry != null) {
                    ResponseMessage msg = AlliBattleService.instance.getTcpForwardErrorResponse(key.getSid(), oldEntry.action, oldEntry.time, RPCErrorType.ErrorDataError);
                    WorldMessageManager.instance.send(key.getUserId(), msg);
                }
            }
        }

        if (expiredData.size() > 0) {
            LoggerService.debug("request-forward crossserver maintain size:{}", expiredData.size());
        }
        CrossMineDataManager.instance.setServerStatus((int) this.serverId, false);
    }

}
