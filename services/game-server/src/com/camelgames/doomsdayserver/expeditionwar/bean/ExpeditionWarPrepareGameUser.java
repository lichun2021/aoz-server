package com.camelgames.doomsdayserver.expeditionwar.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;

@CacheAnnotation(prefix = "expedition_war_prepare_game_user")
public class ExpeditionWarPrepareGameUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 742905143379892671L;
    public static final String EntryTableName = "expedition_war_prepare_game_user";

    private long id;
    private long userId;
    private long activityId;
    private long warId;
    private long seasonIdx;
    private long loopIdx;
    private ExpeditionWarType warType;
    private Map<Integer, Integer> status = Maps.newHashMap(); // 任务状态
    private Map<Long, Long> allianceStatus = Maps.newHashMap(); // 完成任务时所在的联盟,单个任务单独计算
    private Map<Integer, Integer> count = Maps.newHashMap(); // 任务完成数量
    private Map<Integer, Integer> payGids = Maps.newHashMap(); // 已支付的支付项
    private Set<Long> thumbUser = Sets.newHashSet(); // 点赞的玩家
    private boolean finish;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.warId = rs.getLong("war_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.loopIdx = rs.getLong("loop_idx");
        this.warType = IdEnum.get(ExpeditionWarType.class, rs.getInt("war_type"));
        this.status = GameUtility.convertListStringToMap(rs.getString("status"));
        this.allianceStatus = GameUtility.convertListStringToLongMap(rs.getString("alliance_status"));
        this.count = GameUtility.convertListStringToMap(rs.getString("count"));
        this.payGids = GameUtility.convertListStringToMap(rs.getString("pay_gids"));
        this.thumbUser = GameUtility.convertStringToSet(rs.getString("thumb_user"), Long.class);
        this.finish = rs.getBoolean("finish");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "war_id", "season_idx", "loop_idx", "war_type", "status", "alliance_status", "count", "pay_gids", "thumb_user", "finish" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.warId, this.seasonIdx, this.loopIdx, this.warType.id(), GameUtility.convertIntMapToStr(this.status), GameUtility.convertLongMapToStr(this.allianceStatus), GameUtility.convertIntMapToStr(this.count), GameUtility.convertIntMapToStr(this.payGids), GameUtility.convertListToString(this.thumbUser), this.finish };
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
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
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public long getLoopIdx() {
        return loopIdx;
    }

    public void setLoopIdx(long loopIdx) {
        this.loopIdx = loopIdx;
    }

    public ExpeditionWarType getWarType() {
        return warType;
    }

    public void setWarType(ExpeditionWarType warType) {
        this.warType = warType;
    }

    public Map<Integer, Integer> getStatus() {
        return status;
    }

    public void setStatus(Map<Integer, Integer> status) {
        this.status = status;
    }

    public Map<Long, Long> getAllianceStatus() {
        return allianceStatus;
    }

    public void setAllianceStatus(Map<Long, Long> allianceStatus) {
        this.allianceStatus = allianceStatus;
    }

    public Map<Integer, Integer> getCount() {
        return count;
    }

    public void setCount(Map<Integer, Integer> count) {
        this.count = count;
    }

    public Map<Integer, Integer> getPayGids() {
        return payGids;
    }

    public Set<Long> getThumbUser() {
        return thumbUser;
    }

    public void setThumbUser(Set<Long> thumbUser) {
        this.thumbUser = thumbUser;
    }

    public void finishTask(int taskId, long allianceId, int targetCount) {
        status.put(taskId, GameEnums.ActivityTaskStatus.finished.id());
        allianceStatus.put((long)taskId, allianceId);
        count.put(taskId, targetCount);
    }

    public void addTaskCount(int taskId, int newCount) {
        count.put(taskId, newCount);
    }

    public void addThumbUser(long thumbUserId) {
        thumbUser.add(thumbUserId);
    }

    public void addPaymentGidCount(int paymentGid) {
        payGids.put(paymentGid, payGids.getOrDefault(paymentGid, 0) + 1);
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }
}