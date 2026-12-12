package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.catchfish.CatchFishDataManager;
import com.camelgames.doomsdayserver.catchfish.CatchFishDbToolManager;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishAct;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishActServer;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDbToolManager;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.tools.Time;

import java.util.List;

public class CheckCatchFishActivityEvent extends ScheduleEvent {

    @Override
    public void exec() {
        String sql = "select * from " + CatchFishActServer.EntryTableName + " where server_id = ?";
        List<CatchFishActServer> actSvrList = GroupPurchasingDbToolManager.instance.getReadDbTool().queryList(sql, CatchFishActServer.class, new Object[]{ConstantConfig.server_id});
        for (CatchFishActServer server : actSvrList) {
            CatchFishAct act = CatchFishDataManager.instance.getActByActId(server.getActivityId());
            if (act == null) {
                continue;
            }
            CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(server.getActivityId());
            if (actConf == null) {
                continue;
            }
            long aid = actConf.id();
            long delayTime = act.getEndTime() * 1000L + (5 + (int) (Math.random() * 5)) * Time.Minute;
            boolean delay = Time.nowLong() >= delayTime;
            if (!server.isRankReward() && delay) {
                CatchFishActivityService.instance.sendRankReward(aid);
                server.setRankReward(true);
                CatchFishDbToolManager.instance.getWriteDbTool().update(server);
                LoggerService.debug("catch-fish activity {} send rank reward.", actConf.id());
            } else if (!server.isLevelReward() && delay) {
                CatchFishActivityService.instance.sendLevelReward(aid);
                server.setLevelReward(true);
                CatchFishDbToolManager.instance.getWriteDbTool().update(server);
                LoggerService.debug("catch-fish activity {} send level reward.", actConf.id());
            } else if (!server.isAchieveReward() && delay) {
                CatchFishActivityService.instance.sendAchieveReward(aid);
                server.setAchieveReward(true);
                CatchFishDbToolManager.instance.getWriteDbTool().update(server);
                LoggerService.debug("catch-fish activity {} send achieve reward.", actConf.id());
            }
        }
    }

}
