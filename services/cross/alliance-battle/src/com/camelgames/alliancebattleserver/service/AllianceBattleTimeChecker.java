package com.camelgames.alliancebattleserver.service;

import java.util.List;

import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

public class AllianceBattleTimeChecker {

    /**
     * 盟战副本开启后的一小时内，无法宣战
     */
    public static boolean isValidBattleTime(long allianceIdA, long allianceIdB, long battleStartTime) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<GlobalBattleFieldWar> list = dbTool.queryList("select * from " + GlobalBattleFieldWar.EntryTableName + " where war_type=? and left_alliance_id in (?,?)", GlobalBattleFieldWar.class,
                new Object[] { AlliBattleSyncType.raid.id(), allianceIdA, allianceIdB });
        for (GlobalBattleFieldWar l : list) {
            if (l.getStartTime() <= battleStartTime && l.getStartTime() + Time.Hour >= battleStartTime)
                return false;
        }
        return true;
    }

    /**
     * 盟战开始前1小时内不可开启联盟副本
     * 
     * 盟战开启，战斗中不可开启联盟副本
     */
    public static boolean isValidRaidTime(long allianceId, long raidStartTime, long raidFinishTime) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<AlliBattle> list = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where attack_alliance_id=? or defend_alliance_id=? ", AlliBattle.class, new Object[] { allianceId,
                allianceId, });
        for (AlliBattle t : list) {
            long finishTime = t.getEndTime() != 0 ? t.getEndTime() : t.getFinishTime();
            if (t.oneHourBeforeWar() <= raidStartTime && finishTime >= raidStartTime) {
                return false;
            }
        }
        return true;
    }

}
