package com.camelgames.doomsdayserver.log;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.LinkedBlockingQueue;

public class BattleStatPveLogger extends Thread {
    protected JdbcTemplate logJdbcTemplate;
    String tableName;
    LinkedBlockingQueue<BattleStatPveItem> logQueue = new LinkedBlockingQueue<BattleStatPveItem>();
    long currentDate;

    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (`id` BIGINT NOT NULL AUTO_INCREMENT, `battle_id` BIGINT NULL, `create_time` BIGINT NULL, `attack_level` FLOAT NULL, `npc_level` FLOAT NULL, `attack_total_pop` INT NULL, `attack_total_power` BIGINT NULL, `fight_time` INT NULL,  PRIMARY KEY (`id`));";

    public static String drop_table_sql = "drop table if exists `%s`;";

    public static BattleStatPveLogger instance;

    public BattleStatPveLogger() {
        instance = this;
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

    public String getLogTableName(long timeNow) {
        SimpleDateFormat dataFormat = new SimpleDateFormat("yyMMdd");
        return tableName + "_" + dataFormat.format(new Date(timeNow));
    }

    void createLogTable(long timeNow) {
        try {
            String sql = String.format(create_table_sql, getLogTableName(timeNow));
            logJdbcTemplate.execute(sql);
            currentDate = System.currentTimeMillis();
            sql = String.format(drop_table_sql, getLogTableName(timeNow - 60 * Time.Day));
            logJdbcTemplate.execute(sql);
        } catch (Exception e) {
            LoggerService.error("create table {} error", getLogTableName(timeNow), e);
        }
    }

    private int computePop(List<BattleTroopWarriorData> warriors) {
        int pop = 0;
        for (BattleTroopWarriorData w : warriors) {
            for (Entry<Integer, Double> entry : w.soldiers.entrySet()) {
                int gid = entry.getKey();
                int count = (int) Math.round(entry.getValue());
                pop += WarriorConfManager.getInstance().getWarriorPopulation(gid) * count;
            }
        }
        return pop;
    }

    private long computePower(List<BattleTroopWarriorData> warriors) {
        double power = 0;
        for (BattleTroopWarriorData w : warriors) {
            for (Entry<Integer, Double> entry : w.soldiers.entrySet()) {
                int gid = entry.getKey();
                long count = Math.round(entry.getValue());
                WarriorConf soldierConf = WarriorConfManager.getInstance().getWarriorConf(gid);
                if (soldierConf != null) {
                    power += soldierConf.getPower() * count;
                }
            }
        }
        return (long) power;
    }

    public void log(long battleReportId, int fightTime, BattleData battleData, int npcLevel) {
        try {
            BattleStatPveItem item = new BattleStatPveItem();
            item.battleId = battleReportId;
            item.fightTime = fightTime;
            long attackSourceId = battleData.attackArmySourceId;
            for (BattleTroopData troopData : battleData.joinedTroopDataList) {
                int pop = computePop(troopData.warriors);
                long power = computePower(troopData.warriors);

                int cityLevel = (troopData.userView.cityLevel != null ? troopData.userView.cityLevel.intValue() : 0) + 1;
                if (attackSourceId == troopData.armySourceId.longValue()) {
                    item.attackLevel = cityLevel;
                    item.attackTotalPop += pop;
                    item.attackTotalPower += power;
                }
            }
            item.npcLevel = npcLevel;
            item.createTime = Time.nowLong();
            this.logQueue.add(item);
        } catch (Exception e) {
            LoggerService.error("log battle stat error!", e);
        }
    }

    @Override
    public void run() {
        while (true) {
            try {
                if (true) {
                    List<String> logStrs = new ArrayList<String>();
                    long timeNow = Time.nowLong();
                    if (ServerUtility.getDateDiff(currentDate, timeNow) != 0) {
                        createLogTable(timeNow);
                    }

                    while (!logQueue.isEmpty()) {

                        BattleStatPveItem logItem = logQueue.poll();
                        if (logItem != null) {
                            logStrs.add(getInsertData(logItem));
                        }
                        if (logStrs.size() > 100) {
                            break;
                        }
                    }
                    if (logStrs.size() > 0) {
                        String sql = "INSERT INTO " + getLogTableName(timeNow)
                                + " (`battle_id`, `create_time`, `attack_level`, `npc_level`, `attack_total_pop`, `attack_total_power`, `fight_time`) VALUES "
                                + StringUtils.join(logStrs, ",") + ";";
                        logJdbcTemplate.execute(sql);
                    }
                    if (logQueue.size() > 50000) {
                        LoggerService.error("drop schedule event time logger {}", logQueue.size());
                        logQueue.clear();
                    }
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Throwable e) {
                LoggerService.error("add schedule event time logger error", e);
                logQueue.clear();
            }
        }

    }

    private String getInsertData(BattleStatPveItem logItem) {
        return String.format("('%d','%d','%d','%d','%d','%d','%d')", logItem.battleId, logItem.createTime, logItem.attackLevel,
                logItem.npcLevel, logItem.attackTotalPop, logItem.attackTotalPower, logItem.fightTime);
    }


    public static class BattleStatPveItem {
        private long battleId; //战斗录像的id,如果没有就是0
        private long createTime; //记录创建时间
        private int attackLevel; //进攻方平均城堡等级
        private int npcLevel; // 野怪等级
        private int attackTotalPop;
        private long attackTotalPower;
        private int fightTime;
    }

}
