package com.camelgames.doomsdayserver.race;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsAlliance;
import com.camelgames.doomsdayserver.race.bean.AlliVsBet;
import com.camelgames.doomsdayserver.race.bean.AlliVsBetLimit;
import com.camelgames.doomsdayserver.race.bean.AlliVsRoundResult;
import com.camelgames.doomsdayserver.race.bean.AlliVsServerConfig;
import com.camelgames.doomsdayserver.race.bean.AlliVsTeam;
import com.camelgames.doomsdayserver.race.bean.AlliVsTroop;
import com.camelgames.doomsdayserver.race.bean.AlliVsUser;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class AlliVsDbToolManager {

    public static AlliVsDbToolManager instance = new AlliVsDbToolManager();

    public JdbcDBTool getDbTool() {
        return GameStorageManager.getInstance().getAllivsDbTool();
    }

    public List<AlliVsServerConfig> findServerList() {
        return getDbTool().queryList("select * from " + AlliVsServerConfig.EntryTableName + " where status=1", AlliVsServerConfig.class, new Object[] {});
    }

    public List<AlliVs> findAlliVs() {
        return getDbTool().queryList("select * from " + AlliVs.EntryTableName + " where apply_time>=?", AlliVs.class, new Object[] { Time.nowLong() - Time.Week * 4 });
    }

    public List<AlliVsTeam> findAllTeam() {
        return getDbTool().queryList("select * from " + AlliVsTeam.EntryTableName + " where server_id=? and join_time>=?", AlliVsTeam.class, new Object[] { ConstantConfig.server_id, Time.nowLong()
                - Time.Week * 2 });
    }

    public List<AlliVsTroop> findAllTroop() {
        return getDbTool().queryList("select * from " + AlliVsTroop.EntryTableName + " where server_id=? and join_time>=?", AlliVsTroop.class, new Object[] { ConstantConfig.server_id, Time.nowLong()
                - Time.Week * 2 });
    }

    public List<AlliVsRoundResult> findAlliVsRoundResult() {
        return getDbTool().queryList("select * from " + AlliVsRoundResult.EntryTableName + " where server_id=? and create_time>=?", AlliVsRoundResult.class, new Object[] { ConstantConfig.server_id,
                Time.nowLong() - Time.Week * 2 });
    }

    public List<AlliVsBet> findAllBets() {
        return getDbTool().queryList("select * from " + AlliVsBet.EntryTableName + " where server_id=? and bet_time>=?", AlliVsBet.class, new Object[] { ConstantConfig.server_id, Time.nowLong()
                - Time.Week * 2 });
    }

    public List<AlliVsBetLimit> findAllBetLimits() {
        return getDbTool().queryList("select * from " + AlliVsBetLimit.EntryTableName + " where server_id=? and create_time>=?", AlliVsBetLimit.class, new Object[] { ConstantConfig.server_id, Time
                .nowLong() - Time.Week * 2 });
    }

    public List<Long> findAllAllianceIds() {
        return this.getDbTool().getJdbcTemplate().queryForList("select id from " + AlliVsAlliance.EntryTableName + " where server_id=" + ConstantConfig.server_id, Long.class);
    }

    public List<AlliVsAlliance> findAllAlliance() {
        return this.getDbTool().queryList("select * from " + AlliVsAlliance.EntryTableName + " where server_id=?", AlliVsAlliance.class, new Object[] { ConstantConfig.server_id });
    }

    public List<AlliVsUser> findAllUser() {
        return this.getDbTool().queryList("select * from " + AlliVsUser.EntryTableName + " where server_id=?", AlliVsUser.class, new Object[] { ConstantConfig.server_id });
    }

}
