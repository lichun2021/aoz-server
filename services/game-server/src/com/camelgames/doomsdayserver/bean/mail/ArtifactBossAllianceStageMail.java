package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailArtifactBossAllianceStage;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "act_b_as_m")
public class ArtifactBossAllianceStageMail extends MailBasic {

    private static final long serialVersionUID = 3354271927832790026L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ArtifactBossAllianceStage);
    }

    public static transient String EntryTableName = "mail_artifact_boss_alliance_stage";

    private int fightCount;

    private long activityId; //主要是调试和记录用
    private long bossWeek; //主要是调试和记录用

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.fightCount = rs.getInt("fight_count");
        this.activityId = rs.getLong("activity_id");
        this.bossWeek = rs.getLong("boss_week");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "fight_count", "activity_id",
                "boss_week" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), this.fightCount, activityId, bossWeek };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailArtifactBossAllianceStage ext = new ViewMailArtifactBossAllianceStage();
        ext.fightCount = this.fightCount;
        return ext;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getBossWeek() {
        return bossWeek;
    }

    public void setBossWeek(long bossWeek) {
        this.bossWeek = bossWeek;
    }

}
