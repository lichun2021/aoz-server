package com.camelgames.doomsdayserver.log;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleResult;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;

public class BattleLogger extends Thread {

    protected JdbcTemplate logJdbcTemplate;
    long currentDate;
    int alertCounter = 0;
    String tableName;
    ConcurrentLinkedQueue<String> logQueue = new ConcurrentLinkedQueue<String>();
    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` ( `id` bigint(20) NOT NULL AUTO_INCREMENT, `battle_id` bigint(20) DEFAULT NULL, `node_id` bigint(20) DEFAULT NULL, " +
            "`report_id` bigint(20) DEFAULT NULL, `is_attack_win` tinyint(1) DEFAULT NULL, `start_time` bigint(20) DEFAULT NULL, `end_time` bigint(20) DEFAULT NULL, `defenders` text DEFAULT NULL, " +
            "`defend_alli` bigint(20) DEFAULT '-1', `attackers` text DEFAULT NULL, `attack_alli` bigint(20) DEFAULT '-1', `quick_fight` bigint(20) DEFAULT NULL, " +
            "`battle_type` tinyint(1) DEFAULT NULL, `troops` text DEFAULT NULL, `power_lose` text DEFAULT NULL, `survived_soldiers` text DEFAULT NULL, `wounded_soldiers` text DEFAULT NULL,  " +
            "`death_soldiers` text DEFAULT NULL, `kill_soldiers` text DEFAULT NULL, `total_attacker` bigint(20) DEFAULT '0', `total_defender` bigint(20) DEFAULT '0', `attacker_powerlose` bigint(20) DEFAULT '0', " +
            "`defender_powerlose` bigint(20) DEFAULT '0', `kw_first` bigint(20) DEFAULT '0', `kw_second` bigint(20) DEFAULT '0', PRIMARY KEY (`id`)) ENGINE=InnoDB DEFAULT CHARSET=utf8;";
    long currentId;

    public BattleLogger() {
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
        SimpleDateFormat dataFormat = new SimpleDateFormat("yyMMdd");
        return tableName + "_" + dataFormat.format(new Date());
    }

    public String getNextDayTableName(){
        LocalDate nowDay = LocalDate.now();
        LocalDate nextDay = nowDay.plusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMdd");
        return tableName + "_" + nextDay.format(formatter);
    }

    void createLogTable(String tableName, boolean isRefreshCruuentDate) {
        try {

            String sql = String.format(create_table_sql, tableName);
            logJdbcTemplate.execute(sql);


            if(isRefreshCruuentDate) {
                currentDate = System.currentTimeMillis();
                currentId = logJdbcTemplate.queryForLong("select max(id) from " + tableName);
            }

        } catch (Exception e) {
            LoggerService.error("create table {} happened error",tableName, e);
        }
    }

    void checkNewColumns(String tableName) {
        String sql = String.format("show columns from %s like 'attack_alli';", tableName);
        LoggerService.debug("checkNewColumns sql :" + sql);
        boolean hasColumns = (Boolean) logJdbcTemplate.query(sql, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                return rs.next();
            }
        });
        LoggerService.debug("checkNewColumns hasColumns : " + hasColumns);
        if (!hasColumns) {
            sql = String.format("ALTER TABLE %s " +
                    "ADD COLUMN `attack_alli` bigint(20) DEFAULT '-1' AFTER `attackers`, " +
                    "ADD COLUMN `defend_alli` bigint(20) DEFAULT '-1' AFTER `defenders`", tableName);
            LoggerService.debug("checkNewColumns alter table : " + sql);
            logJdbcTemplate.execute(sql);
        }
    }

    public void log(BattleResult battleResult) {
        logQueue.add(getLogSql(battleResult));
    }

    String getLogSql(BattleResult battleResult) {

        StringBuilder sb = new StringBuilder();
        sb.append("insert into ");
        sb.append(getLogTableName());
        sb.append(
                "(battle_id, node_id, report_id, is_attack_win, start_time, end_time, defenders, defend_alli, attackers, attack_alli, quick_fight, battle_type, troops, power_lose, " +
                        "survived_soldiers, wounded_soldiers, death_soldiers, kill_soldiers,total_attacker,total_defender,attacker_powerlose,defender_powerlose,kw_first,kw_second) values(");
        sb.append(battleResult.battle.getId()).append(",");
        sb.append(battleResult.mapNode.getId()).append(",");
        if (battleResult.battleReport == null) {
            sb.append(-1).append(",");
        } else {
            sb.append(battleResult.battleReport.getId()).append(",");
        }
        sb.append(battleResult.isAttackerWin ? 1 : 0).append(",");
        sb.append(battleResult.battle.getStartTime()).append(",");
        sb.append(battleResult.battle.getFinishTime()).append(",");
        sb.append("'").append(StringUtils.join(battleResult.defenders, ",")).append("',");
        sb.append(battleResult.defendAlli).append(",");
        sb.append("'").append(StringUtils.join(battleResult.attackers, ",")).append("',");
        sb.append(battleResult.attackAlli).append(",");
        sb.append(battleResult.battle.isQuickFight() ? 1 : 0).append(",");
        sb.append(battleResult.battle.getType().id()).append(",");
        Map<Long, Long> troops = new HashMap<Long, Long>();
        for (TroopInfo troopInfo : battleResult.troops) {
            troops.put(troopInfo.getUserId(), troopInfo.getId());
        }
        sb.append("'").append(JsonUtils.toString(troops)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.powerLoseMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.survivedSoldierMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.woundedSoliderMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.deathSoliderMap)).append("',");
        sb.append("'").append(JsonUtils.toString(battleResult.killSoliderMap)).append("',");
        sb.append(battleResult.attackers != null ? battleResult.attackers.size() : 0).append(",");
        sb.append(battleResult.defenders != null ? battleResult.defenders.size() : 0).append(",");
        long attacker_powerlose = 0;
        long defender_powerlose = 0;
        if (battleResult.powerLoseMap != null) {
            for (Entry<Long, Integer> ent : battleResult.powerLoseMap.entrySet()) {
                if (battleResult.attackers != null && battleResult.attackers.contains(ent.getKey())) {
                    attacker_powerlose += ent.getValue();
                }
                if (battleResult.defenders != null && battleResult.defenders.contains(ent.getKey())) {
                    defender_powerlose += ent.getValue();
                }
            }
        }
        sb.append(attacker_powerlose).append(",");
        sb.append(defender_powerlose).append(",");
        sb.append(battleResult.kwfirst ? 1 : 0).append(",");
        sb.append(battleResult.kwsecond ? 1 : 0).append(")");

        return sb.toString();
    }

    public void run() {
        while (true) {
            try {
                while (!logQueue.isEmpty()) {
                    String sql = logQueue.poll();
                    if (sql != null) {
                        if (ServerUtility.getDateDiff(currentDate, System.currentTimeMillis()) != 0) {
                            createLogTable(getLogTableName(), true);
                            createLogTable(getNextDayTableName(), false);
                            checkNewColumns(getLogTableName());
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
