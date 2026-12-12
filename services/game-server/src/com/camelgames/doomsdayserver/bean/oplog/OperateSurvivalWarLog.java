package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "operate_survival_war_log_")
public class OperateSurvivalWarLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "operate_survival_war_log";

    private long warId;
    // 活动ID
    private long activityId;
    // 轮次ID
    private int roundId;
    // 场次ID
    private int matchId;
    // 类型
    private SurvivalWarLog type;
    // 道具信息
    private int gid;
    private int level;
    // 累计购买
    private int count;
    // 购买花费-活动代币
    private int coin;
    // 购买花费-金条
    private int mojo;
    // 购买花费-游戏代币
    private int aozCoin;
    // 购买花费-免费次数
    private int free;
    // 累计使用
    private int cost;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.activityId = rs.getLong("activity_id");
        this.roundId = rs.getInt("round_id");
        this.matchId = rs.getInt("match_id");
        this.type = IdEnum.get(SurvivalWarLog.class, rs.getInt("type"));
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.coin = rs.getInt("coin");
        this.mojo = rs.getInt("mojo");
        this.aozCoin = rs.getInt("aoz_coin");
        this.free = rs.getInt("free");
        this.cost = rs.getInt("cost");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "uid", "date_id", "last_time", "city_level",
                "war_id", "activity_id", "round_id", "match_id", "type",
                "gid", "level", "count", "coin", "mojo", "aoz_coin", "free", "cost"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, userId, uid, dateId, lastTime, cityLevel,
                warId, activityId, roundId, matchId, type.id(),
                gid, level, count, coin, mojo, aozCoin, free, cost
        };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {
                "count", "cost"
        };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void setKey(GameEnums.SurvivalWarLog type, long userId, int dateId, long activityId, int roundId, int gid, int level, long warId, int matchId) {
        super.create(userId, dateId, 0);
        this.type = type;
        this.activityId = activityId;
        this.roundId = roundId;
        this.gid = gid;
        this.level = level;
        this.warId = warId;
        this.matchId = matchId;
    }

    public boolean isKey(GameEnums.SurvivalWarLog type, int dateId, long activityId, int roundId, int gid, int level, long warId, int matchId) {
        return this.type.equals(type) && this.dateId == dateId && this.activityId == activityId && this.roundId == roundId && this.matchId == matchId && this.warId == warId && this.gid == gid && this.level == level;
    }

    public void incByCoin(int count, int cost) {
        this.count += count;
        this.coin += cost;
    }

    public void incByGold(int count, int cost) {
        this.count += count;
        this.mojo += cost;
    }

    public void incByAozCoin(int count, int cost) {
        this.count += count;
        this.aozCoin += cost;
    }

    public void incForFree(int count) {
        this.count += count;
        this.free += count;
    }

    public void dec(int cost) {
        this.cost += cost;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        this.matchId = matchId;
    }

    public SurvivalWarLog getType() {
        return type;
    }

    public void setType(SurvivalWarLog type) {
        this.type = type;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getCoin() {
        return coin;
    }

    public void setCoin(int coin) {
        this.coin = coin;
    }

    public int getMojo() {
        return mojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

    public int getAozCoin() {
        return aozCoin;
    }

    public void setAozCoin(int aozCoin) {
        this.aozCoin = aozCoin;
    }

    public int getFree() {
        return free;
    }

    public void setFree(int free) {
        this.free = free;
    }

    public int getCost() {
        return cost;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }
}
