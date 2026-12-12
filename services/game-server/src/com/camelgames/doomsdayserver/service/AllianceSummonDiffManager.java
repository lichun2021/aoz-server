package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.SummonMonsterConfManager;
import com.camelgames.doomsdayserver.configs.SummonMonsterLevelConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.utils.Triple;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;

public class AllianceSummonDiffManager {

    public static AllianceSummonDiffManager instance = new AllianceSummonDiffManager();

    private int difficulty = 1;

    public void onBootstrap() {
        loadDiff();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadDiff();
            }

            @Override
            public String getId() {
                return "AllianceSummonDiffManager";
            }
        }, Time.Minute, Time.Minute);
    }

    private void loadDiff() {
        int oldDiff = this.difficulty;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        int diff = (Integer) dbTool.getJdbcTemplate().query("select * from server_summon_diff", new Object[] {}, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    try {
                        int d = rs.getInt("diff");
                        int min = rs.getInt("min_svr");
                        int max = rs.getInt("max_svr");
                        if (min <= ConstantConfig.server_id && ConstantConfig.server_id <= max) {
                            return d;
                        }
                    } catch (Exception exp) {
                        LoggerService.error("load server_summon_diff error.", exp);
                    }
                }
                return -1;
            }

        });
        difficulty = diff <= 0 ? 1 : diff;
        if (Bootstrap.isStarted() && difficulty != oldDiff) {
            List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long uid : users) {
                CommonResponse.getUpdate(uid).summonMonsterDiff = this.difficulty;
            }
        }
    }

    public Triple<Integer, Integer, Integer> randomMonster() {
        RandomElementFactory<Triple<Integer, Integer, Integer>> factory = new RandomElementFactory<Triple<Integer, Integer, Integer>>();
        SummonMonsterLevelConf conf = SummonMonsterConfManager.instance.getMonsterConf();
        for (Triple<Integer, Integer, Integer> t : conf.getMonster()) {
            factory.add(t, t.getZ());
        }
        return factory.get();
    }

    public int getDifficulty() {
        return SummonMonsterConfManager.instance.getDifficulty();
    }

    public int getSummonMonsterExpireTime() {
    	SummonMonsterLevelConf conf = SummonMonsterConfManager.instance.getMonsterConf();
    	return conf.getSummonMonsterExpireTime();
    }

    public int getSummonMonsterCityLevel() {
    	SummonMonsterLevelConf conf = SummonMonsterConfManager.instance.getMonsterConf();
    	return conf.getSummonMonsterCityLevel();
    }

    public int getSummonMonsterCountLimit() {
    	SummonMonsterLevelConf conf = SummonMonsterConfManager.instance.getMonsterConf();
    	return conf.getSummonMonsterCountLimit();
    }

    public int getSummonMonsterJoinAlliTime() {
    	SummonMonsterLevelConf conf = SummonMonsterConfManager.instance.getMonsterConf();
    	return conf.getSummonMonsterJoinAlliTime();
    }

}
