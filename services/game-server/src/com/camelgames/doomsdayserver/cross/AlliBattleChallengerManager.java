package com.camelgames.doomsdayserver.cross;

import java.util.List;

import com.camelgames.doomsdayserver.configs.CrossChallengerConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AlliBattleChallengerManager {

    public static AlliBattleChallengerManager instance = new AlliBattleChallengerManager();

    private List<Long> challenge6 = Lists.newArrayList(); // 巅峰军团联盟ID

    public void onBootstrap() {
        loadFromDB();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {

            @Override
            public void exec() {
                loadFromDB();
            }

            @Override
            public String getId() {
                return "AlliBattleChallengerManager";
            }
        }, Time.Minute, Time.Minute / 2);
    }

    public void loadFromDB() {
        JdbcDBTool dbTool = AlliBattleDBToolManager.instance.getReadDbTool();

        long challenge6Score = CrossChallengerConfManager.getChallenge6Score();

        List<Long> allianceIds = dbTool.getJdbcTemplate().queryForList("select id from " + CrossAllianceExt.EntryTableName + " where score>=" + challenge6Score + " order by score desc, id asc",
                Long.class);
        if (allianceIds.size() > 0) {
            int size = (int) (allianceIds.size() * GlobalConf.instance.getCrossChallengerRate());
            if (size > 0) {
                size = Math.min(size, 100);
                this.challenge6 = allianceIds.subList(0, size);
            }
        }
    }

    public int getAlliChallenger(long allianceId, long score) {
        if (challenge6.contains(allianceId)) {
            return CrossChallengerConfManager.getChallenge6Rank();
        }
        return CrossChallengerConfManager.getChallengeRank(score);
    }

}
