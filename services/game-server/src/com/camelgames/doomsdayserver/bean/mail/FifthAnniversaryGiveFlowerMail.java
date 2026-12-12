package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "f_a_g_f_m")
public class FifthAnniversaryGiveFlowerMail extends MailBasic {

    private static final long serialVersionUID = -3083837867098699812L;
    public static transient List<GameEnums.MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(GameEnums.MailType.FifthAnniversaryGiveFlowerReward);
        ValidateTypes.add(GameEnums.MailType.FifthAnniversaryFlowerReward);
        ValidateTypes.add(GameEnums.MailType.FifthAnniversaryFlowerTop10);
        ValidateTypes.add(GameEnums.MailType.FifthAnniversaryFlowerEndReward);
    }

    public static transient String EntryTableName = "fifth_anniversary_give_flower_mail";
    public long activityId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), this.activityId};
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
