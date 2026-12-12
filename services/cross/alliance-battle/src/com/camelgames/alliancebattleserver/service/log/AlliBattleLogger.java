package com.camelgames.alliancebattleserver.service.log;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Constants;
import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.battle.BattleResult;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

public class AlliBattleLogger extends Thread {

    protected JdbcTemplate logJdbcTemplate;
    long currentDate;
    int alertCounter = 0;
    String tableName;
    ConcurrentLinkedQueue<String> logQueue = new ConcurrentLinkedQueue<String>();
    public static String create_table_sql = "CREATE TABLE `%s` (  `id` bigint(20) NOT NULL AUTO_INCREMENT,  `battle_id` bigint(20) DEFAULT NULL,  `node_id` bigint(20) DEFAULT NULL,  `report_id` bigint(20) DEFAULT NULL,  `is_attack_win` tinyint(1) DEFAULT NULL, "
            + " `start_time` bigint(20) DEFAULT NULL,  `defenders` varchar(2000) DEFAULT NULL,  `attackers` varchar(2000) DEFAULT NULL,  `quick_fight` bigint(20) DEFAULT NULL,  `battle_type` tinyint(1) DEFAULT NULL,  "
            + "`troops` TEXT  DEFAULT NULL,   `power_lose` varchar(1000) DEFAULT NULL,  "
            + "`survived_soldiers` TEXT  DEFAULT NULL,  `wounded_soldiers` TEXT  DEFAULT NULL,  `death_soldiers` TEXT  DEFAULT NULL,  `kill_soldiers` TEXT  DEFAULT NULL,  PRIMARY KEY (`id`)) ENGINE=MyISAM DEFAULT CHARSET=utf8;";
    long currentId;

    public AlliBattleLogger() {
        start();
    }

    public JdbcTemplate getLogJdbcTemplate() {
        return logJdbcTemplate;
    }

    public void setLogJdbcTemplate(JdbcTemplate logJdbcTemplate) {
        this.logJdbcTemplate = logJdbcTemplate;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getLogTableName() {
        SimpleDateFormat dataFormat = new SimpleDateFormat("MMdd");
        return tableName + "_" + dataFormat.format(new Date());
    }

    void createLogTable() {
        try {
            boolean existed = (Boolean) logJdbcTemplate.query("SHOW TABLES LIKE '" + getLogTableName() + "'", new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    return rs.next();
                }
            });
            if (!existed) {
                String sql = String.format(create_table_sql, getLogTableName());
                logJdbcTemplate.execute(sql);
            }
            currentDate = System.currentTimeMillis();
            currentId = logJdbcTemplate.queryForLong("select max(id) from " + getLogTableName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void log(BattleResult battleResult) {
        logQueue.add(getLogSql(battleResult));
    }

    String getLogSql(BattleResult battleResult) {

        StringBuilder sb = new StringBuilder();
        sb.append("insert into ");
        sb.append(getLogTableName());
        sb.append("(battle_id, node_id, report_id, is_attack_win, start_time, defenders, attackers, quick_fight, battle_type, troops, power_lose, survived_soldiers, wounded_soldiers, death_soldiers, kill_soldiers) values(");
        sb.append(battleResult.battle.getId()).append(",");
        sb.append(battleResult.mapNode.getId()).append(",");
        if (battleResult.battleReport == null) {
            sb.append(-1).append(",");
        } else {
            sb.append(battleResult.battleReport.getId()).append(",");
        }
        sb.append(battleResult.isAttackerWin ? 1 : 0).append(",");
        sb.append(battleResult.battle.getStartTime()).append(",");
        sb.append("'").append(StringUtils.join(battleResult.defenders, ",")).append("',");
        sb.append("'").append(StringUtils.join(battleResult.attackers, ",")).append("',");
        sb.append(battleResult.battle.isQuickFight() ? 1 : 0).append(",");
        sb.append(battleResult.battle.getType().id()).append(",");
        Map<Long, Long> troops = new HashMap<Long, Long>();
        for (TroopInfo troopInfo : battleResult.troops) {
            troops.put(troopInfo.getUserId(), troopInfo.getUserId());
        }
        sb.append("'").append(JsonUtils.toString(troops)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.powerLoseMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.survivedSoldierMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.woundedSoliderMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.deathSoliderMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.killSoldierPopMap)).append("')");

        return sb.toString();
    }

    public void run() {
        while (true) {
            try {
                while (!logQueue.isEmpty()) {
                    String sql = logQueue.poll();
                    if (sql != null) {
                        if (ServerUtility.getDateDiff(currentDate, System.currentTimeMillis()) != 0) {
                            createLogTable();
                        }
                        logJdbcTemplate.update(sql);
                    }
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Exception e) {
                LoggerService.error("add log error", e);
                logQueue.clear();
            }

        }
    }
}
