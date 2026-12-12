package com.camelgames.doomsdayserver.cross.bean.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingMemberBeanOfGlobal;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

/**
 * @Title: TeamRacingGlobalScore
 * @ClassName: com.camelgames.doomsdayserver.cross.bean.teamracing.TeamRacingGlobalScore.java
 * @Description: 组队竞赛跨服积分数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-06-16
 */
@CacheAnnotation(prefix = "team_racing_global_score")
public class TeamRacingGlobalScore extends EntryObject implements SqlObject {

    public static final String EntryTableName = "team_racing_global_score";
    private static final long serialVersionUID = 5348609880649754401L;

    protected long id;
    protected long activityId;
    protected int groupId;
    protected long teamId;
    protected String teamName;
    protected String leaderName;
    protected String leaderAlliShortName;
    protected long leaderIcon;
    protected int memberNum;
    protected int serverId;
    protected long score;
    protected long addTime;
    protected List<TeamRacingMemberBeanOfGlobal> members = Lists.newArrayList();
    protected String memberData;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.groupId = rs.getInt("group_id");
        this.teamId = rs.getLong("team_id");
        this.teamName = rs.getString("team_name");
        this.leaderName = rs.getString("leader_name");
        this.leaderIcon = rs.getLong("leader_icon");
        this.leaderAlliShortName = rs.getString("leader_alli_short_name");
        this.memberNum = rs.getInt("member_num");
        this.serverId = rs.getInt("server_id");
        this.score = rs.getLong("score");
        this.addTime = rs.getLong("add_time");
        this.members = JSON.parseArray(rs.getString("member_data"), TeamRacingMemberBeanOfGlobal.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "activity_id", "group_id", "team_id", "team_name", "leader_name", "leader_icon", "leader_alli_short_name", "member_num",
                "server_id", "score",
                "add_time",
                "member_data"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.activityId, this.groupId, this.teamId, this.teamName, this.leaderName, this.leaderIcon, this.leaderAlliShortName,
                this.memberNum,
                this.serverId, this.score,
                this.addTime,
                JSONObject.toJSONString(this.members)};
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
        return true;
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

    public void setId(long id) {
        this.id = id;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public long getTeamId() {
        return teamId;
    }

    public void setTeamId(long teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }


    public long getAddTime() {
        return addTime;
    }

    public void setAddTime(long addTime) {
        this.addTime = addTime;
    }

    public int getMemberNum() {
        return memberNum;
    }

    public void setMemberNum(int memberNum) {
        this.memberNum = memberNum;
    }

    public String getMemberData() {
        return memberData;
    }

    public void setMemberData(String memberData) {
        this.memberData = memberData;
    }

    public List<TeamRacingMemberBeanOfGlobal> getMembers() {
        return members;
    }

    public void setMembers(List<TeamRacingMemberBeanOfGlobal> members) {
        this.members = members;
    }

    public String getLeaderName() {
        return leaderName;
    }

    public void setLeaderName(String leaderName) {
        this.leaderName = leaderName;
    }

    public long getLeaderIcon() {
        return leaderIcon;
    }

    public void setLeaderIcon(long leaderIcon) {
        this.leaderIcon = leaderIcon;
    }

    public String getLeaderAlliShortName() {
        return leaderAlliShortName;
    }

    public void setLeaderAlliShortName(String leaderAlliShortName) {
        this.leaderAlliShortName = leaderAlliShortName;
    }
}
