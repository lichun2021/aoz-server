package com.camelgames.doomsdayserver.cross.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleMatchFlag;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class UpdateAlliBattleMatchFlagEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        long serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (serverOpenTime == 0) {
            return;
        }

        int matchType = serverOpenTime + GlobalConf.instance.getAlliBattleMatchDay() * Time.Day <= Time.nowLong() ? 1 : 0;
        JdbcDBTool dbTool = AlliBattleDBToolManager.instance.getWriteDbTool();
        List<AlliBattleMatchFlag> flags = dbTool.queryList("select * from " + AlliBattleMatchFlag.EntryTableName + " where server_id=" + ConstantConfig.server_id, AlliBattleMatchFlag.class,
                new Object[] {});
        if (flags.isEmpty()) {
            AlliBattleMatchFlag flag = new AlliBattleMatchFlag();
            flag.setServerId(ConstantConfig.server_id);
            flag.setMatchType(matchType);
            dbTool.save(flag);
        } else {
            for (AlliBattleMatchFlag flag : flags) {
                if (flag.getMatchType() != matchType) {
                    flag.setMatchType(matchType);
                    dbTool.update(flag);
                }
            }
        }
    }

}
