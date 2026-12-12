package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailWorldBossRank;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_WorldBossRank")
public class WorldBossRankMail extends MailBasic {

    private static final long serialVersionUID = -1047636941398521625L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.WorldBossRankReward);
    }

    public static transient String EntryTableName = "mail_world_boss_rank";

    private int activityNum;
    private long activityId;
    private int rank;
    private int activityType;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        activityId = rs.getLong("activity_id");
        activityNum = rs.getInt("activity_num");
        rank = rs.getInt("rank");
        activityType = rs.getInt("activity_type");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "activity_id", "activity_num",
                "`rank`", "activity_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), activityId, activityNum, rank, activityType };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailWorldBossRank view = new ViewMailWorldBossRank();
        view.activityNum = this.activityNum;
        view.rank = rank;
        view.activityType = this.activityType > 0 ? activityType : ActivityType.WorldBoss.id();
        return view;
    }

    public int getActivityNum() {
        return activityNum;
    }

    public void setActivityNum(int activityNum) {
        this.activityNum = activityNum;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public int getActivityType() {
        return activityType;
    }

    public void setActivityType(int activityType) {
        this.activityType = activityType;
    }

}
