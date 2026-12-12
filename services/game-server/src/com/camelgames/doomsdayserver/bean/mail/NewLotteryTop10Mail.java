package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "new_lottery_top10_mail")
public class NewLotteryTop10Mail extends MailBasic {
    private static final long serialVersionUID = 4552123608402297177L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    public static transient String EntryTableName = "mail_new_lottery_top10";
    
    private long activityId;
    
    static {
        ValidateTypes.add(MailType.newLotteryTop10Mail);
    }
    
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, GameUtility.convertListToString(reward),
                activityId };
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
    
    public void setActivityId(long id) {
        activityId = id;
    }
}
