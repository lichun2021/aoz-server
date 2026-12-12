package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlNoticeData;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "unrivaled_monthly_mail")
public class UnrivaledMonthlyMail extends MailBasic {

    public static transient List<GameEnums.MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(GameEnums.MailType.UnrivaledMonthlyActivityTop10);
        ValidateTypes.add(GameEnums.MailType.UnrivaledMonthlyActivityRank);
        ValidateTypes.add(GameEnums.MailType.UnrivaledMonthlyActivityEndReward);
    }

    public static final String EntryTableName = "unrivaled_monthly_mail";
    public long activityId;
    public List<Integer> itemGids = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.itemGids = GameUtility.convertStringToList(rs.getString("item_gid"), Integer.class);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id", "item_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), this.activityId, GameUtility.convertListToString(this.itemGids) };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        if (itemGids.isEmpty()) {
            return null;
        } else {
            ViewUnrivaledMonthlNoticeData data = new ViewUnrivaledMonthlNoticeData();
            data.itemGids = itemGids;
            return data;
        }
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public List<Integer> getItemGids() {
        return itemGids;
    }

    public void setItemGids(List<Integer> itemGids) {
        this.itemGids = itemGids;
    }
}
