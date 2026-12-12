package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "survival_war_flag_alli_")
public class SurvivalWarFlagAlli extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_flag_alliance";

    private long id;
    private long warId;
    private long allianceId;
    private long activityId;
    private int serverId;
    // 赛季ID
    private int seasonId;
    // 轮次
    private int roundId;
    // 匹配分组
    private int groupId;
    // 当前轮次的据点积分territory_score
    private long terriScore;
    //地块 分数相同时候增加地块比较项
    private List<Integer> terrList = Lists.newArrayList();
    // 首次积分
    private long firstScore;
    private long timePoint;
    // 联盟成员杀敌积分
    private long goal;
    private long startTime;
    private int preFightMail; // 战斗开启前30分钟邮件,改数据库中这个字段时要搜pre_fight_mail
    private int fightMail; // 战斗开启后的邮件,改数据库中这个字段时要搜fight_mail
    private int rankMail; // 排名邮件,改数据库中这个字段时要搜rank_mail
    private int ladderRank;//排行 这场war中的排行
    private int ladderXp;//段位分
    private int matchMail;
    // private int oldLadderRank;
    // private int oldLadderStar;
    // private int oldLadderXp;
    // private int newLadderRank;
    // private int newLadderStar;
    // private int newLadderXp;
    // private int totalXp; // 赛季积分
    // private int extraXp; // 段位加成
    // private int maxLadderRank;// 本场战斗开始前最高段位,用来发奖
    // private int maxLadderStar;// 本场战斗开始前最高星级,用来发奖

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.activityId = rs.getLong("activity_id");
        this.serverId = rs.getInt("server_id");
        this.seasonId = rs.getInt("season_id");
        this.roundId = rs.getInt("round_id");
        this.groupId = rs.getInt("group_id");
        this.terriScore = rs.getLong("terri_score");
        this.terrList = GameUtility.convertStringToList(rs.getString("terr_list"), Integer.class);
        this.firstScore = rs.getLong("first_score");
        this.timePoint = rs.getLong("time_point");
        this.goal = rs.getLong("goal");
        this.startTime = rs.getLong("start_time");
        this.preFightMail = rs.getInt("pre_fight_mail");
        this.fightMail = rs.getInt("fight_mail");
        this.rankMail = rs.getInt("rank_mail");
        this.matchMail = rs.getInt("match_mail");
        this.ladderRank = rs.getInt("ladder_rank");
        this.ladderXp = rs.getInt("ladder_xp");
        // this.oldLadderRank = rs.getInt("old_ladder_rank");
        // this.oldLadderStar = rs.getInt("old_ladder_star");
        // this.oldLadderXp = rs.getInt("old_ladder_xp");
        // this.newLadderRank = rs.getInt("new_ladder_rank");
        // this.newLadderStar = rs.getInt("new_ladder_star");
        // this.newLadderXp = rs.getInt("new_ladder_xp");
        // this.totalXp = rs.getInt("total_xp");
        // this.extraXp = rs.getInt("extra_xp");
        // this.maxLadderRank = rs.getInt("max_ladder_rank");
        // this.maxLadderStar = rs.getInt("max_ladder_star");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "war_id", "alliance_id", "activity_id", "server_id", "season_id", "round_id", "group_id", "terri_score", "terr_list", "first_score", "time_point", "goal", "start_time", "pre_fight_mail", "fight_mail", "rank_mail",
                "ladder_rank", "ladder_xp", "match_mail"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.warId, this.allianceId, this.activityId, this.serverId, this.seasonId, this.roundId, this.groupId, this.terriScore,
                GameUtility.convertListToString(this.terrList), this.firstScore, this.timePoint, this.goal, this.startTime, this.preFightMail, this.fightMail, this.rankMail,
                this.ladderRank, this.ladderXp, matchMail
        };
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
        return new String[] {"alliance_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {"terri_score", "first_score", "pre_fight_mail", "fight_mail", "rank_mail", "goal", "match_mail"};
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] {allianceId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getSeasonId() {
        return seasonId;
    }

    public void setSeasonId(int seasonId) {
        this.seasonId = seasonId;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public long getTerriScore() {
        return terriScore;
    }

    public void setTerriScore(long terriScore) {
        this.terriScore = terriScore;
    }

    public List<Integer> getTerrList() {
        return terrList;
    }

    public void setTerrList(List<Integer> terrList) {
        this.terrList = terrList;
    }

    public long getFirstScore() {
        return firstScore;
    }

    public void setFirstScore(long firstScore) {
        this.firstScore = firstScore;
    }

    public long getTimePoint() {
        return timePoint;
    }

    public void setTimePoint(long timePoint) {
        this.timePoint = timePoint;
    }

    public long getTotalTerrScore() {
        return this.terriScore + this.firstScore + this.timePoint;
    }

    public long getGoal() {
        return goal;
    }

    public void setGoal(long goal) {
        this.goal = goal;
    }

    public void addGoal(long addGoal) {
        this.goal += addGoal;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public int getPreFightMail() {
        return preFightMail;
    }

    public void setPreFightMail(int preFightMail) {
        this.preFightMail = preFightMail;
    }

    public int getFightMail() {
        return fightMail;
    }

    public void setFightMail(int fightMail) {
        this.fightMail = fightMail;
    }

    public int getRankMail() {
        return rankMail;
    }

    public void setRankMail(int rankMail) {
        this.rankMail = rankMail;
    }

    public int getLadderRank() {
        return ladderRank;
    }

    public void setLadderRank(int ladderRank) {
        this.ladderRank = ladderRank;
    }

    public int getLadderXp() {
        return ladderXp;
    }

    public void setLadderXp(int ladderXp) {
        this.ladderXp = ladderXp;
    }

    public int getMatchMail() {
        return matchMail;
    }

    public void setMatchMail(int matchMail) {
        this.matchMail = matchMail;
    }
}
