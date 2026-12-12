package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.TreasureNodeInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearExpireTreasureNodeEvent extends ScheduleEvent {

    private long allianceId;

    public ClearExpireTreasureNodeEvent(long allianceId) {
        super(0);
        this.allianceId = allianceId;
    }

    @Override
    public void exec() {
        try {
            int expireTime = Time.nowInt() - GlobalConf.instance.getTreasuerMineExpireTime();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            String sql = "";
            if (allianceId == AllianceInfo.NO_ALLIANCE) {
                sql = "select node_id from " + TreasureNodeInfo.EntryTableName + " where summon_time<" + expireTime;
            } else {
                sql = "select node_id from " + TreasureNodeInfo.EntryTableName + " where alliance_id=" + allianceId;
            }
            List<Long> expireNodes = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
            for (long nodeId : expireNodes) {
                TreasureService.instance.refresh(nodeId);
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + allianceId;
    }

}
