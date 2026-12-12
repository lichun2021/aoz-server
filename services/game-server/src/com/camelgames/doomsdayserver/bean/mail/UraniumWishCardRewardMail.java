package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.util.List;

@CacheAnnotation(prefix = "mail_u_w_c_r")
public class UraniumWishCardRewardMail extends MailBasic {

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.UraniumWishCardReward);
    }

    public static transient String EntryTableName = "mail_uranium_wish_card_reward";

    private long activityId;

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.activityId
        };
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
