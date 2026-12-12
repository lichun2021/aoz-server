package com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

@CacheAnnotation(prefix = "group_purchasing_user_score_")
public class GroupPurchasingUserScore extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "group_purchasing_user_score";

    private long id;
    private long actId;
    private long userId;
    private long allianceId;
    private int score;
    private List<Integer> status;
    private String lottery;
    private boolean alliancePay;
    private boolean serverPay;
    private int lotteryReward;
    private boolean guide;
    private boolean alliNoti;
    private int alliLike;
    private int svrLike;
    private long refreshTime;
    private boolean popup;
    // 个人奖励tip
    private Set<Integer> finishNewTips = Sets.newHashSet();
    // 联盟奖励tip
    private Set<Integer> allianceNewTips = Sets.newHashSet();
    // 世界奖励tip
    private Set<Integer> serverNewTips = Sets.newHashSet();
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.score = rs.getInt("score");
        this.status = GameUtility.convertStringToList(rs.getString("status"), Integer.class);
        this.lottery = rs.getString("lottery");
        this.lotteryReward = rs.getInt("lottery_reward");
        this.alliancePay = rs.getBoolean("alliance_pay");
        this.serverPay = rs.getBoolean("server_pay");
        this.guide = rs.getBoolean("guide");
        this.alliNoti = rs.getBoolean("alli_noti");
        this.alliLike = rs.getInt("alli_like");
        this.svrLike = rs.getInt("svr_like");
        this.refreshTime = rs.getLong("refresh_time");
        this.popup = rs.getBoolean("popup");
        this.finishNewTips = GameUtility.convertStringToSet(rs.getString("finish_new_tips"), Integer.class);
        this.allianceNewTips = GameUtility.convertStringToSet(rs.getString("alliance_new_tips"), Integer.class);
        this.serverNewTips = GameUtility.convertStringToSet(rs.getString("server_new_tips"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "user_id", "alliance_id", "score", "status", "lottery", "alliance_pay",
                "server_pay", "lottery_reward", "guide", "alli_noti", "alli_like", "svr_like", "refresh_time",
                "popup", "finish_new_tips", "alliance_new_tips", "server_new_tips" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, userId, allianceId, score, GameUtility.convertListToString(status), lottery,
                alliancePay, serverPay, lotteryReward, guide, alliNoti, alliLike, svrLike, refreshTime, popup, GameUtility.convertListToString(finishNewTips),
                GameUtility.convertListToString(allianceNewTips), GameUtility.convertListToString(serverNewTips)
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
        return new String[] { "user_id" };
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
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public List<Integer> getStatus() {
        return status;
    }

    public void setStatus(List<Integer> status) {
        this.status = status;
    }

    public String getLottery() {
        return lottery;
    }

    public void setLottery(String lottery) {
        this.lottery = lottery;
    }

    public boolean isAlliancePay() {
        return alliancePay;
    }

    public void setAlliancePay(boolean alliancePay) {
        this.alliancePay = alliancePay;
    }

    public boolean isServerPay() {
        return serverPay;
    }

    public void setServerPay(boolean serverPay) {
        this.serverPay = serverPay;
    }

    public int getLotteryReward() {
        return lotteryReward;
    }

    public void setLotteryReward(int lotteryReward) {
        this.lotteryReward = lotteryReward;
    }

    public boolean isGuide() {
        return guide;
    }

    public void setGuide(boolean guide) {
        this.guide = guide;
    }

    public boolean isAlliNoti() {
        return alliNoti;
    }

    public void setAlliNoti(boolean alliNoti) {
        this.alliNoti = alliNoti;
    }

    public int getAlliLike() {
        return alliLike;
    }

    public void setAlliLike(int alliLike) {
        this.alliLike = alliLike;
    }

    public void alliLike() {
        this.alliLike++;
    }

    public int getSvrLike() {
        return svrLike;
    }

    public void setSvrLike(int svrLike) {
        this.svrLike = svrLike;
    }

    public void svrLike() {
        this.svrLike++;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public boolean isPopup() {
        return popup;
    }

    public void setPopup(boolean popup) {
        this.popup = popup;
    }

    public Set<Integer> getFinishNewTips() {
        return finishNewTips;
    }

    public Set<Integer> getAllianceNewTips() {
        return allianceNewTips;
    }

    public Set<Integer> getServerNewTips() {
        return serverNewTips;
    }
}
