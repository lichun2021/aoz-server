package com.camelgames.doomsdayserver.bean;

import com.camelgames.UnknownException;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "battle_st")
public class UserBattleStatistic extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776999L;

    public static final String EntryTableName = "user_battle_stat";

    public static enum UserBattleStatType {
        winCount, loseCount, attackWin, attackLose, defenceWin, detectCount, killCount, deathCount, cureCount, defenceLose, gatherRes, transportRes, startmarch;
    }

    long userId;
    int winCount;
    int loseCount;
    int attackWin; // 攻城胜利
    int attackLose; // 攻城失败
    int defenceWin; // 守城胜利
    int detectCount;
    long killCount;
    int deathCount;
    int cureCount;
    int defenceLose;// 守城失败, 只记录被打玩家防守失败的情况,不算协防
    int gatherRes; // 记录玩家历史采集总次数，包括精英矿,发送采集邮件的时候记录
    int transportRes; // 记录玩家历史运输总次数,发送协防邮件的时候记录
    int startMarch; // 记录玩家全部start_march行为次数，包括采集, 部队出发的时候计算

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        winCount = rs.getInt("win_count");
        loseCount = rs.getInt("lose_count");
        attackWin = rs.getInt("attack_win");
        attackLose = rs.getInt("attack_lose");
        defenceWin = rs.getInt("defence_win");
        detectCount = rs.getInt("detect_count");
        killCount = rs.getLong("kill_count");
        deathCount = rs.getInt("death_count");
        cureCount = rs.getInt("cure_count");
        this.defenceLose = rs.getInt("defence_lose");
        this.gatherRes = rs.getInt("gather_res");
        this.transportRes = rs.getInt("transport_res");
        this.startMarch = rs.getInt("start_march");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "win_count", "lose_count", "attack_win", "attack_lose", "defence_win", "detect_count", "kill_count", "death_count", "cure_count", "defence_lose", "gather_res",
                "transport_res", "start_march" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.winCount, this.loseCount, this.attackWin, this.attackLose, this.defenceWin, this.detectCount, this.killCount, this.deathCount, this.cureCount,
                this.defenceLose, this.gatherRes, this.transportRes, this.startMarch };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getWinCount() {
        return winCount;
    }

    public void setWinCount(int winCount) {
        this.winCount = winCount;
    }

    public int getLoseCount() {
        return loseCount;
    }

    public void setLoseCount(int loseCount) {
        this.loseCount = loseCount;
    }

    public int getAttackWin() {
        return attackWin;
    }

    public void setAttackWin(int attackWin) {
        this.attackWin = attackWin;
    }

    public int getAttackLose() {
        return attackLose;
    }

    public void setAttackLose(int attackLose) {
        this.attackLose = attackLose;
    }

    public int getDefenceWin() {
        return defenceWin;
    }

    public void setDefenceWin(int defenceWin) {
        this.defenceWin = defenceWin;
    }

    public int getDetectCount() {
        return detectCount;
    }

    public void setDetectCount(int detectCount) {
        this.detectCount = detectCount;
    }

    public long getKillCount() {
        return killCount;
    }
    
    public int getKillCountInt() {
        return (int) Math.min(killCount, 2000000000);
    }

    public void setKillCount(long killCount) {
        this.killCount = killCount;
    }

    public int getDeathCount() {
        return deathCount;
    }

    public void setDeathCount(int deathCount) {
        this.deathCount = deathCount;
    }

    public int getCureCount() {
        return cureCount;
    }

    public void setCureCount(int cureCount) {
        this.cureCount = cureCount;
    }

    public void addBattleStatSoldierForKill(UserBattleStatType type, Map<Integer, Integer> map) {
        long count = 0;
        if (map == null) {
            return;
        }

        for (int v : map.values())
            count += v;
        switch (type) {
            case killCount:
                this.killCount += count;
                break;
            case deathCount:
            case cureCount:
            default:
                throw new UnknownException();
        }
    }

    public void addBattleStatSolider(UserBattleStatType type, Map<Integer, Integer> map) {
        int count = 0;
        if (map == null) {
            return;
        }

        for (int v : map.values())
            count += v;
        switch (type) {
        case deathCount:
            this.deathCount += count;
            break;
        case cureCount:
            this.cureCount += count;
            break;
        case killCount:
        default:
            throw new UnknownException();
        }
    }

    public void addBattleStat(UserBattleStatType type, int count) {
        switch (type) {
        case attackWin:
            this.winCount++;
            this.attackWin++;
            break;
        case attackLose:
            this.loseCount++;
            this.attackLose++;
            break;
        case defenceWin:
            this.winCount++;
            this.defenceWin++;
            break;
        case detectCount:
            this.detectCount++;
            break;
        case killCount:
            this.killCount += count;
            break;
        case deathCount:
            this.deathCount += count;
            break;
        case cureCount:
            this.cureCount += count;
            break;
        case defenceLose:
            this.defenceLose++;
            break;
        case gatherRes:
            this.gatherRes++;
            break;
        case transportRes:
            this.transportRes++;
            break;
        case startmarch:
            this.startMarch++;
            break;
        default:
            break;
        }
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getDefenceLose() {
        return defenceLose;
    }

    public int getGatherRes() {
        return gatherRes;
    }

    public int getTransportRes() {
        return transportRes;
    }

    public int getStartMarch() {
        return startMarch;
    }

    public void setDefenceLose(int defenceLose) {
        this.defenceLose = defenceLose;
    }

    public void setGatherRes(int gatherRes) {
        this.gatherRes = gatherRes;
    }

    public void setTransportRes(int transportRes) {
        this.transportRes = transportRes;
    }

    public void setStartMarch(int startMarch) {
        this.startMarch = startMarch;
    }

}