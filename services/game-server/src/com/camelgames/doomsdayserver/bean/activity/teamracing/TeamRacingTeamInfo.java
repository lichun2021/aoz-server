package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

/**
 * @Title: TeamRacingTeamInfo
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo.java
 * @Description: 队伍信息对象
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-08-06
 */
@CacheAnnotation(prefix = "team_racing_team_info")
public class TeamRacingTeamInfo extends EntryObject implements SqlObject, Comparable {
    public static final String EntryTableName = "team_racing_team_info";
    private static final long serialVersionUID = -6795895076290347327L;

    protected long id;
    protected long activityId;
    protected String name;
    protected String shortName;
    protected GameEnums.GameLanguage language;
    protected long alliId;
    protected int memberNum;
    protected long score;
    protected int mvpScore;
    protected long updateTime;
    protected int limitColor;
    protected int limitLv;

    protected double totalColor;
    protected int totalLevel;

    protected List<TeamRacingMemberBeanOfGlobal> members = Lists.newArrayList();
    protected String memberData;
    protected int serverId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.name = rs.getString("name");
        this.shortName = rs.getString("short_name");
        this.language = IdEnum.get(GameEnums.GameLanguage.class, rs.getInt("language"));
        this.alliId = rs.getLong("alli_id");
        this.score = rs.getLong("score");
        this.mvpScore = rs.getInt("mvp_score");

        this.memberNum = rs.getInt("member_num");
        this.limitColor = rs.getInt("limit_color");
        this.limitLv = rs.getInt("limit_lv");

        this.totalColor = rs.getDouble("total_color");
        this.totalLevel = rs.getInt("total_lv");
        this.updateTime = rs.getLong("update_time");

        this.members = JSON.parseArray(rs.getString("member_data"), TeamRacingMemberBeanOfGlobal.class);
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "activity_id", "name", "short_name", "language", "alli_id",
                "member_num", "limit_color", "limit_lv", "total_color", "total_lv", "score", "mvp_score", "update_time", "member_data", "server_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.activityId, this.name, this.shortName,
                this.language.id(), this.alliId,
                this.memberNum, this.limitColor, this.limitLv, totalColor, totalLevel,
                score, mvpScore, updateTime, JSONObject.toJSONString(this.members), serverId};
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[]{"id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[]{this.id};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }

    public GameEnums.GameLanguage getLanguage() {
        return language;
    }


    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public void setLanguage(GameEnums.GameLanguage language) {
        this.language = language;
    }


    public int getMemberNum() {
        return memberNum;
    }

    public void setMemberNum(int memberNum) {
        this.memberNum = memberNum;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }


    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getMvpScore() {
        return mvpScore;
    }

    public void setMvpScore(int mvpScore) {
        this.mvpScore = mvpScore;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public long getAlliId() {
        return alliId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public int getLimitColor() {
        return limitColor;
    }

    public void setLimitColor(int limitColor) {
        this.limitColor = limitColor;
    }

    public int getLimitLv() {
        return limitLv;
    }

    public void setLimitLv(int limitLv) {
        this.limitLv = limitLv;
    }

    public double getTotalColor() {
        return totalColor;
    }

    public void setTotalColor(double totalColor) {
        this.totalColor = totalColor;
    }

    public int getTotalLevel() {
        return totalLevel;
    }

    public void setTotalLevel(int totalLevel) {
        this.totalLevel = totalLevel;
    }

    public List<TeamRacingMemberBeanOfGlobal> getMembers() {
        return members;
    }

    public void setMembers(List<TeamRacingMemberBeanOfGlobal> members) {
        this.members = members;
    }

    public String getMemberData() {
        return memberData;
    }

    public void setMemberData(String memberData) {
        this.memberData = memberData;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    @Override
    public int compareTo(Object o) {
        TeamRacingTeamInfo teamInfo = (TeamRacingTeamInfo) o;
        double dValue = teamInfo.getTotalColor() - this.getTotalColor();
        if (dValue > 0) {
            return 1;
        } else if (dValue < 0) {
            return -1;
        } else {
            int lvDvalue = teamInfo.totalLevel - this.totalLevel;
            if (lvDvalue > 0) {
                return 1;
            } else if (lvDvalue < 0) {
                return -1;
            } else {
                int memDvalue = teamInfo.memberNum - this.memberNum;
                if (memDvalue > 0) {
                    return 1;
                } else if (memDvalue < 0) {
                    return -1;
                } else {
                    return 0;
                }

            }
        }
    }
}