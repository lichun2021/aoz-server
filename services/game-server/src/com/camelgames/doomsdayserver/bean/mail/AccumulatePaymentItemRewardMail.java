package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_accu_p_i_r_")
public class AccumulatePaymentItemRewardMail extends MailBasic {

    private static final long serialVersionUID = -8725008027523183281L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AccumulatePaymentItemReward);
    }

    public static transient String EntryTableName = "mail_accumulate_payment_item_reward";

    private long activityId;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), activityId };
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
