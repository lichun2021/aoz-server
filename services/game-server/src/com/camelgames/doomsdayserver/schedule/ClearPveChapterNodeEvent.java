package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.PveChapterNodeInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserPveChapterService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.PveChapterNode;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ClearPveChapterNodeEvent extends ScheduleEvent {

    public ClearPveChapterNodeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug(this.getId() + " start");
        try {
            int expireTime = Time.nowInt() - GlobalConf.instance.getPveChapterNodeExpireTime();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            String sql = "select node_id from " + PveChapterNodeInfo.EntryTableName + " where last_attack_time<" + expireTime;
            List<Long> expireNodes = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
            for (long nodeId : expireNodes) {
                MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                if (node.isPveChapterNode()) {
                    UserPveChapterService.instance.deletePveNode((PveChapterNode) node);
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
