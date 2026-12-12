package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Set;

@CacheAnnotation(prefix = "alliance_treasure_user")
public class UserAllianceTreasureActivity extends UserActivityBasic {
    private static final long serialVersionUID = 6321705644673539771L;

    public static final String EntryTableName = "user_alliance_treasure";
    
    private long boundAllianceId;
    private int boundStatus;
    private long mojoTotal;
    private long mojoAlliance;
    private float amount;
    private int thumbNumber;
    private int questScore;
    private int questOneProcess;
    private int questOneRewardStatus;
    private int questTwoProcess;
    private int questTwoRewardStatus;
    private int latestQuestTime;
    private int personalRewardLevel;
    private int allianceRewardLevel;
    private String personalRewardStatus;
    private String allianceRewardStatus;
    private boolean firstAppear;

    private Set<Integer> finishNewTips = Sets.newHashSet();
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.boundAllianceId = rs.getLong("bound_alliance_id");
        this.boundStatus = rs.getInt("bound_status");
        this.mojoTotal = rs.getLong("mojo_total");
        this.mojoAlliance = rs.getLong("mojo_alliance");
        this.amount = rs.getFloat("amount");
        this.thumbNumber = rs.getInt("thumb_number");
        this.questScore = rs.getInt("quest_score");
        this.questOneProcess = rs.getInt("quest_1_process");
        this.questOneRewardStatus = rs.getInt("quest_1_reward_status");
        this.questTwoProcess = rs.getInt("quest_2_process");
        this.questTwoRewardStatus = rs.getInt("quest_2_reward_status");
        this.latestQuestTime = rs.getInt("latest_quest_time");
        this.personalRewardLevel = rs.getInt("personal_reward_level");
        this.allianceRewardLevel = rs.getInt("alliance_reward_level");
        this.personalRewardStatus = rs.getString("personal_reward_status");
        this.allianceRewardStatus = rs.getString("alliance_reward_status");
        this.firstAppear = rs.getBoolean("first_appear");
        this.finishNewTips = GameUtility.convertStringToSet(rs.getString("finish_new_tips"), Integer.class);
    }
    
    @Override
    protected String[] getExtraColumns() {
        return new String[] {"bound_alliance_id", "bound_status", 
                "mojo_total", "mojo_alliance", "amount", "thumb_number", 
                "quest_score","quest_1_process", "quest_1_reward_status", "quest_2_process", "quest_2_reward_status", "latest_quest_time", 
                "personal_reward_level", "alliance_reward_level",
                "personal_reward_status", "alliance_reward_status",
                "first_appear", "finish_new_tips" };
    }
    
    @Override
    protected Object[] getExtraValues() {
        return new Object[] {boundAllianceId, boundStatus,
                mojoTotal, mojoAlliance, amount, thumbNumber, 
                questScore, questOneProcess, questOneRewardStatus, questTwoProcess, questTwoRewardStatus, latestQuestTime,
                personalRewardLevel, allianceRewardLevel,
                personalRewardStatus, allianceRewardStatus,
                firstAppear, GameUtility.convertListToString(finishNewTips)};
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getBoundAllianceId() {
        return boundAllianceId;
    }
    
    public void setBoundAllianceId(long allianceId) {
        this.boundAllianceId = allianceId;
    }
    
    public int getBoundStatus() {
        return boundStatus;
    }
    
    public void setBoundStatus(int status) {
        this.boundStatus = status;
    }
    
    public long getMojoTotal() {
        return mojoTotal;
    }
    
    public void setMojoTotal(long mojoTotal) {
        this.mojoTotal = mojoTotal;
    }
    
    public long getMojoAlliance() {
        return mojoAlliance;
    }
    
    public void setMojoAlliance(long mojoAlliance) {
        this.mojoAlliance = mojoAlliance;
    }
    
    public float getAmount() {
        return amount;
    }
    
    public void setAmount(float amount) {
        this.amount = amount;
    }
    
    public int getThumbNumber() {
        return thumbNumber;
    }
    
    public void setThumbNumber(int number) {
        this.thumbNumber = number;
    }
    
    public int getQuestScore() {
        return questScore;
    }
    
    public void setQuestScore(int score) {
        this.questScore = score;
    }
    
    public int getQuestOneProcess() {
        return questOneProcess;
    }
    
    public void setQuestOneProcess(int process) {
        this.questOneProcess = process;
    }
    
    public int getQuestOneRewardStatus() {
        return questOneRewardStatus;
    }
    
    public void setQuestOneRewardStatus(int status) {
        this.questOneRewardStatus = status;
    }
    
    public int getQuestTwoProcess() {
        return questTwoProcess;
    }
    
    public void setQuestTwoProcess(int process) {
        this.questTwoProcess = process;
    }
    
    public int getQuestTwoRewardStatus() {
        return questTwoRewardStatus;
    }
    
    public void setQuestTwoRewardStatus(int status) {
        this.questTwoRewardStatus = status;
    }
    
    public int getLatestQuestTime() {
        return latestQuestTime;
    }
    
    public void setLatestQuestTime(int timestamp) {
        this.latestQuestTime = timestamp;
    }
    
    public int getPersonalRewardLevel() {
        return personalRewardLevel;
    }
    
    public void setPersonalRewardLevel(int personalRewardLevel) {
        this.personalRewardLevel = personalRewardLevel;
    }
    
    public int getAllianceRewardLevel() {
        return allianceRewardLevel;
    }
    
    public void setAllianceRewardLevel(int allianceRewardLevel) {
        this.allianceRewardLevel = allianceRewardLevel;
    }
    
    public String getPersonalRewardStatus() {
        return personalRewardStatus;
    }
    
    public void setPersonalRewardStatus(String status) {
        this.personalRewardStatus = status;
    }
    
    public String getAllianceRewardStatus() {
        return allianceRewardStatus;
    }
    
    public void setAllianceRewardStatus(String status) {
        this.allianceRewardStatus = status;
    }  
    
    public boolean getFirstAppear() {
        return firstAppear;
    }
    
    public void setFirstAppear(boolean appear) {
        this.firstAppear = appear;
    }
    
    public int getQuestProcess(int day) {
        if (day == 1) return questOneProcess;
        if (day == 2) return questTwoProcess;
        return 0;
    }
    
    public void setQuestProcess(int day, int process) {
        if (day == 1) questOneProcess = process;
        if (day == 2) questTwoProcess = process;
    }
    
    public int getQuestRewardStatus(int day) {
        if (day == 1) return questOneRewardStatus;
        if (day == 2) return questTwoRewardStatus;
        return 0;
    }
    
    public void setQuestRewardStatus(int day, int status) {
        if (day == 1) questOneRewardStatus = status;
        if (day == 2) questTwoRewardStatus = status;
    }
    
    public void setRewardStatus(int rewardType, int level, int status, int day) {
        if (rewardType == 1) { // 个人奖励
            if (level > personalRewardStatus.length()) return;
            int pos = 0;
            while (pos < level-1) pos++;
            StringBuilder record = new StringBuilder(personalRewardStatus);
            record.setCharAt(pos, Character.forDigit(status, 10));
            personalRewardStatus = record.toString();
        }
        else if (rewardType == 2) { // 联盟奖励
            if (level > allianceRewardStatus.length()) return;
            int pos = 0;
            while (pos < level-1) pos++;
            StringBuilder record = new StringBuilder(allianceRewardStatus);
            record.setCharAt(pos, Character.forDigit(status, 10));
            allianceRewardStatus = record.toString();
        }
        else if (rewardType == 3) { // 任务奖励
            if (day == 1) questOneRewardStatus = status;
            if (day == 2) questTwoRewardStatus = status;
        }
    }
    
    public int getAimPersonalRewardStatus(int level) { // 0:未完成 1：完成可领奖 2：已领奖
        if (level > personalRewardStatus.length()) return 0;
        int pos = 0;
        while (pos < level-1) pos++;
        return Character.valueOf(personalRewardStatus.charAt(pos)) - '0';
    }
    
    // 如果置为1(可领奖)的最高位的前面某些位为0(未完成)，那么前面这些位也应置为1，因为也一并完成，可领奖了
    public void setAimPersonalRewardStatusOne(int level) {
        int pos = 0;
        StringBuilder record = new StringBuilder(personalRewardStatus);
        if (record.length() < level) {
            char[] padding = new char[level - record.length()];
            Arrays.fill(padding, '0');
            record.append(padding);
        }
        while (pos < level) {
            if (record.charAt(pos) == '0') record.setCharAt(pos, '1'); // 0:未完成 1：完成可领奖 2：已领奖
            pos++;
        }
        personalRewardStatus = record.toString();
    }

    public int getAimMilestoneRewardStatus(int level) { // 0:未完成 1：完成可领奖 2：已领奖
        if (level > allianceRewardStatus.length()) return 0;
        int pos = 0;
        while (pos < level-1) pos++;
        return Character.valueOf(allianceRewardStatus.charAt(pos)) - '0';
    }
    
    // 如果置为1(可领奖)的最高位的前面某些位为0(未完成)，那么前面这些位也应置为1，因为也一并完成，可领奖了
    public void setAimMilestoneRewardStatusOne(int level) {
        int pos = 0;
        StringBuilder record = new StringBuilder(allianceRewardStatus);
        if (record.length() < level) {
            char[] padding = new char[level - record.length()];
            Arrays.fill(padding, '0');
            record.append(padding);
        }
        while (pos < level) {
            if (record.charAt(pos) == '0') record.setCharAt(pos, '1'); // 0:未完成 1：完成可领奖 2：已领奖 
            pos++;
        }
        allianceRewardStatus = record.toString();
    }
    
    public int getMilestoneRewardType(int level) {  // level<=2 免费玩家可领， level>2付费玩家可领, 免费玩家type=0,付费玩家type=1 
        return level <= 2 ? 0 : 1;
    }

    public Set<Integer> getFinishNewTips() {
        return finishNewTips;
    }
}
