package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.SummonMonsterNodeInfo;
import com.camelgames.doomsdayserver.service.AllianceSummonDiffManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSummonService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.SummonMonsterNode;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearExpireSummonMonsterEvent extends ScheduleEvent {

    private long allianceId;

    public ClearExpireSummonMonsterEvent(long allianceId) {
        super(0);
        this.allianceId = allianceId;
    }

    @Override
    public void exec() {
        try {
            int expireTime = Time.nowInt() - AllianceSummonDiffManager.instance.getSummonMonsterExpireTime();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            String sql = "";
            if (allianceId == AllianceInfo.NO_ALLIANCE) {
                sql = "select node_id from " + SummonMonsterNodeInfo.EntryTableName + " where summon_time<" + expireTime;
            } else {
                sql = "select node_id from " + SummonMonsterNodeInfo.EntryTableName + " where alliance_id=" + allianceId;
            }
            List<Long> expireNodes = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
            for (long nodeId : expireNodes) {
                MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                if (node.isSummonMonster() && !node.isInBattle()) {
                    AllianceSummonService.instance.deleteSummonNode((SummonMonsterNode) node);
                }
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
