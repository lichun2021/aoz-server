package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_c_f_a_r_")
public class CatchFishActRewardMail extends MailBasic {

    private static final long serialVersionUID = -7209185033767239265L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CatchFishAchieveReward);
        ValidateTypes.add(MailType.CatchFishLevelReward);
        ValidateTypes.add(MailType.CatchFishRankReward);
        ValidateTypes.add(MailType.CatchFishTop10);
    }
    
    public static transient String EntryTableName = "mail_catch_fish_act";

    private long activityId;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.activityId};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        return null;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

}
