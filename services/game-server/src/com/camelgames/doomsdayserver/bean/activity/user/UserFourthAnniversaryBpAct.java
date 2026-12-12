package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpReward;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@CacheAnnotation(prefix = "u_f_a_bp_")
public class UserFourthAnniversaryBpAct extends UserActivityBasic {

    private static final long serialVersionUID = 9162688596243897988L;

    public static final String EntryTableName = "user_fourth_anniversary_bp";
    // 已解锁高级奖励
    private static final int UNLOCK = 1;

    private int score;
    // (打点)
    private int level;
    private boolean unlockSenior;
    // 已领取的奖励
    private Set<Integer> layerSet = Sets.newHashSet();
    // 已领取的高级奖励
    private Set<Integer> layerSeniorSet = Sets.newHashSet();
    // 红点提示
    private Set<Integer> tips = Sets.newHashSet();

    @Override
    public String toString() {
        return "UserForthAnniversaryBpAct{" +
                "userId=" + userId +
                ", activityId=" + activityId +
                ", score=" + score +
                ", level=" + level +
                ", unlockAdvanced=" + unlockSenior +
                ", layers=" + Arrays.toString(layerSet.toArray()) +
                ", layersSenior=" + Arrays.toString(layerSeniorSet.toArray()) +
                '}';
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.score = rs.getInt("score");
        this.level = rs.getInt("level");
        this.unlockSenior = rs.getInt("unlock_senior") == UNLOCK;
        this.layerSet = GameUtility.convertStringToSet(rs.getString("layers"), Integer.TYPE);
        this.layerSeniorSet = GameUtility.convertStringToSet(rs.getString("layers_senior"), Integer.TYPE);
        this.tips = GameUtility.convertStringToSet(rs.getString("tips"), Integer.TYPE);
    }

    private Map<Integer, ViewFourthAnniversaryBpReward> convertStringToView(String str) {
        Map<Integer, ViewFourthAnniversaryBpReward> viewMap = Maps.newHashMap();
        String[] arr = str.split(";");
        for (String s : arr) {
            String[] sArr = s.split(",");
            ViewFourthAnniversaryBpReward view = new ViewFourthAnniversaryBpReward();
            view.level = Integer.parseInt(sArr[0]);
            view.freeRewardState = Integer.parseInt(sArr[1]);
            view.paidRewardState = Integer.parseInt(sArr[2]);
            viewMap.put(view.level, view);
        }
        return viewMap;
    }

    private String convertViewToString(Collection<ViewFourthAnniversaryBpReward> views) {
        List<String> viewList = Lists.newArrayList();
        for (ViewFourthAnniversaryBpReward view : views) {
            viewList.add(Joiner.on(",").join(Arrays.asList(view.level, view.freeRewardState, view.paidRewardState)));
        }
        return Joiner.on(";").join(viewList);
    }
    
    @Override
    protected String[] getExtraColumns() {
        return new String[] { "score", "level", "unlock_senior", "layers", "layers_senior", "tips"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] {
                score, level, unlockSenior ? UNLOCK : 0, GameUtility.convertListToString(layerSet), GameUtility.convertListToString(layerSeniorSet),
                GameUtility.convertListToString(tips)
        };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public boolean isUnlockSenior() {
        return unlockSenior;
    }

    public void setUnlockSenior(boolean unlockSenior) {
        this.unlockSenior = unlockSenior;
    }

    public Set<Integer> getLayerSet() {
        return layerSet;
    }

    public boolean hasLayer(int level) {
        return layerSet.contains(level);
    }

    public void addLayer(int level) {
        layerSet.add(level);
    }

    public Set<Integer> getLayerSeniorSet() {
        return layerSeniorSet;
    }

    public boolean hasLayerSenior(int level) {
        return layerSeniorSet.contains(level);
    }

    public void addLayerSenior(int level) {
        layerSeniorSet.add(level);
    }

    public Set<Integer> getTips() {
        return tips;
    }

    public void addTips(int tipId) {
        this.tips.add(tipId);
    }
}
