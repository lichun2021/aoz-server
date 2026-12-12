package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceHelpRequest;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class CheckAllianceHelpRequestEvent extends ScheduleEvent {

    public CheckAllianceHelpRequestEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug(this.getId() + " start...");
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<AllianceHelpRequest> reqs = dbTool.queryList("select * from help_request where (helped_count>total_count) or (alliance_id=0);", AllianceHelpRequest.class, new Object[] {});
            for (AllianceHelpRequest req : reqs) {
                if (req.getAllianceId() == AllianceInfo.NO_ALLIANCE) {
                    dbTool.delete(req);
                } else {
                    req.setHelpedCount(req.getTotalCount());
                    dbTool.update(req);
                }
            }
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
