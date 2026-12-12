package com.camelgames.alliancebattleserver.schedule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.world.WorldAllianceWar;
import com.camelgames.alliancebattleserver.world.WorldAllianceWarManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;

public class AlliBattleSnapCheckEvent extends ScheduleEvent {
    @Override
    public void exec() {
        LoggerService.debug("alli battle snap check ");
        Map<Long, WorldAllianceWar> allAllianceWarMap = WorldAllianceWarManager.instance.getAllAllianceWar();
        List<Long> warIdList = new ArrayList<Long>();
        for (WorldAllianceWar war : allAllianceWarMap.values()) {
            warIdList.add(war.getId());
        }

        if (warIdList.size() > 0) {
            String sql = "select * from alli_battle where id in (" + StringUtils.join(warIdList, ",") + ");";
            JdbcDBTool dbtool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            List<AlliBattle> battleList = dbtool.queryList(sql, AlliBattle.class, new Object[0]);
            for (AlliBattle alliWar : battleList) {
                RequestContext.addOuterEvent(new AlliBattleSyncSnapEvent(alliWar.getId()));
            }

        }
    }
}
