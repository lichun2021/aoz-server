package com.camelgames.doomsdayserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarNoticeType;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 每个游戏服务器只能修改自己的数据
 */
@CacheAnnotation(prefix = "stwar_rew_f")
public class SpaceWarRewardFlag extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "space_war_reward_flag";

    private long id;
    private long warId;
    private long userId;
    private long allianceId;
    private List<Reward> rewards = Lists.newArrayList();
    private int rank;
    private SpaceWarNoticeType notice = SpaceWarNoticeType.RelamRank;
    private boolean send;
    private boolean win;
    private int attackServerId;
    private int defendServerId;
    private long startTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.rewards = RewardUtil.from(rs.getString("rewards"));
        this.rank = rs.getInt("rank");
        this.notice = IdEnum.get(SpaceWarNoticeType.class, rs.getInt("notice"));
        this.send = rs.getBoolean("send");
        this.win = rs.getBoolean("win");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.startTime = rs.getLong("start_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "user_id", "alliance_id", "rewards", "`rank`", "notice", "send", "win", "attack_server_id", "defend_server_id", "start_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.userId, this.allianceId, RewardUtil.to(this.rewards), this.rank, this.notice.id(), this.send, this.win, this.attackServerId,
                this.defendServerId, this.startTime };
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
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
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getWarId() {
        return warId;
    }

    public long getUserId() {
        return userId;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void addReward(List<Reward> addReward) {
        this.rewards = RewardUtil.combine(this.rewards, addReward);
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public SpaceWarNoticeType getNotice() {
        return notice;
    }

    public void setNotice(SpaceWarNoticeType notice) {
        this.notice = notice;
    }

    public boolean isSend() {
        return send;
    }

    public void setSend(boolean send) {
        this.send = send;
    }

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public int getAttackServerId() {
        return attackServerId;
    }

    public int getDefendServerId() {
        return defendServerId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
    }

    public void setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

}
