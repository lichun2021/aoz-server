package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceTreasureMail;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "alliance_treasure_reward_mail")
public class AllianceTreasureActivityRewardMail  extends MailBasic {
    
    private static final long serialVersionUID = 9117122608402297075L;
    
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    
    public static transient String EntryTableName = "mail_alliance_treasure_activity_reward";
    
    static {
        ValidateTypes.add(MailType.AllianceTreasurePreview);
        ValidateTypes.add(MailType.AllianceTreasurePersonalReward);
        ValidateTypes.add(MailType.AllianceTreasureAllianceReward);
        ValidateTypes.add(MailType.AllianceTreasureQuestReward);
        ValidateTypes.add(MailType.AllianceTreasureTopReward);
    }
    
    private long activityId;
    private long rewardTime;
    
    //给客户端的ext data
    private String titleStr;
    private String contentStr;
    private String allianceName;
    private String allianceShortName;
    private long rewardLevelGold;
    private int milestoneLevel;
    private int hallBoostGid;
    private int flagBoostGid;
    
    public AllianceTreasureActivityRewardMail() {}
    //未领的奖励
    public AllianceTreasureActivityRewardMail(long rewardLevelGold, int milestoneLevel, String title, String content) {
        this.rewardLevelGold = rewardLevelGold;
        this.milestoneLevel = milestoneLevel;
        this.hallBoostGid = 0;
        this.flagBoostGid = 0;
        this.titleStr = title;
        this.contentStr = content;
        this.allianceName = "";
        this.allianceShortName = "";
    }
    // 大奖邮件
    public AllianceTreasureActivityRewardMail(long rewardLevelGold, int milestoneLevel, 
            int hallBoostGid, int flagBoostGid,
            String title, String content, String allianceName, String allianceShortName) {
        this.rewardLevelGold = rewardLevelGold;
        this.milestoneLevel = milestoneLevel;
        this.hallBoostGid = hallBoostGid;
        this.flagBoostGid = flagBoostGid;
        this.titleStr = title;
        this.contentStr = content;
        this.allianceName = allianceName;
        this.allianceShortName = allianceShortName;
    }
    
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.rewardTime = rs.getLong("reward_time");
        this.titleStr = rs.getString("title_str");
        this.contentStr = rs.getString("content_str");
        this.allianceName = rs.getString("alli_name");
        this.allianceShortName = rs.getString("alli_short_name");
        this.rewardLevelGold = rs.getLong("reward_level_gold");
        this.milestoneLevel = rs.getInt("milestone_level");
        this.hallBoostGid = rs.getInt("hall_boost_gid");
        this.flagBoostGid = rs.getInt("flag_boost_gid");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "activity_id", "reward_time",
                "title_str", "content_str", "alli_name", "alli_short_name", "reward_level_gold", "milestone_level", "hall_boost_gid", "flag_boost_gid"};
    }
    
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                activityId, rewardTime,
                titleStr, contentStr, allianceName, allianceShortName, rewardLevelGold, milestoneLevel, hallBoostGid, flagBoostGid};
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    @Override
    public MessageBase getExtData() {
        ViewAllianceTreasureMail view = new ViewAllianceTreasureMail();
        view.gold = rewardLevelGold;
        view.milestoneLevel = milestoneLevel;
        view.hallBoostGid = hallBoostGid;
        view.flagBoostGid = flagBoostGid;
        view.title = titleStr;
        view.content = contentStr;
        view.allianceName = allianceName;
        view.allianceShortName = allianceShortName;
        return view;
    }
    
    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
    
    public long getRewardTime() {
        return rewardTime;
    }
    
    public void setRewardTime(long time) {
        this.rewardTime = time;
    }
    
    public String getTitleStr() {
        return titleStr;
    }
    
    public void setTitleStr(String str) {
        this.titleStr = str;
    }
    
    public String getContentStr() {
        return contentStr;
    }
    
    public void setContentStr(String str) {
        this.contentStr = str;
    }
    
    public long getRewardLevelGold() {
        return rewardLevelGold;
    }
    
    public void setRewardLevelGold(long gold) {
        this.rewardLevelGold = gold;
    } 
    
    public int getMilestoneLevel() {
        return milestoneLevel;
    }
    
    public void setMilestoneLevel(int level) {
        this.milestoneLevel = level;
    }
    
    public int getHallBoostGid() {
        return hallBoostGid;
    }
    
    public void setHallBoostGid(int gid) {
        this.hallBoostGid = gid;
    }
    
    public int getFlagBoostGid() {
        return flagBoostGid;
    }
    
    public void setFlagBoostGid(int gid) {
        this.flagBoostGid = gid;
    }
    
    public String getAllianceName() {
        return allianceName;
    }
    
    public void setAllianceName(String s) {
        allianceName = s;
    }
    
    public String getAllianceShortName() {
        return allianceShortName;
    }
    
    public void setAllianceShortName(String s) {
        allianceShortName = s;
    }
}
