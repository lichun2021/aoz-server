package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.ArtifactBossNodeInfo;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAct;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.world.ArtifactBossNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.storage.mysql.JdbcDBTool;


public class ClearExpireArtifactBossNodeEvent extends ScheduleEvent {

    public ClearExpireArtifactBossNodeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            ArtifactBossActivityConf actConf = ArtifactBossActivityManager.instance.getCurrentActivity();
            if (actConf == null) {
                return;
            }
            long bossWeek = ArtifactBossService.instance.getCurBossWeek();
            ArtifactBossAct act = ArtifactBossService.instance.findArtifactBossAct(actConf.getId(), bossWeek);
            if (act == null || act.getTodayGid() < 0) {
                return;
            }
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            String sql = "select node_id from " + ArtifactBossNodeInfo.EntryTableName + " where gid!=" + act.getTodayGid();
            List<Long> expireNodes = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
            for (long nodeId : expireNodes) {
                MapNode readNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (readNode.isArtifactBoss() && !(readNode.isInBattle() || readNode.getAllTroops().size() > 0)) {
                    MapNode writeNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                    ArtifactBossService.instance.deleteArtifactBossNode((ArtifactBossNode) writeNode);
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
