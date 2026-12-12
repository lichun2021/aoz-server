package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

@CacheAnnotation(prefix = "et_s_r_m")
public class EmergencyTrainingStageRewardMail extends MailBasic {

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.EmergencyTrainingStageReward);
    }

    public static transient String EntryTableName = "mail_et_stage_reward";

    private long activityId;
    private Set<Integer> stageIds = Sets.newHashSet();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.stageIds = GameUtility.convertStringToSet(rs.getString("stage_id"), Integer.TYPE);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "activity_id", "stage_id"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.activityId, GameUtility.convertListToString(this.stageIds)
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

    public Set<Integer> getStageIds() {
        return stageIds;
    }

    public void setStageIds(Set<Integer> stageIds) {
        this.stageIds = stageIds;
    }

}
