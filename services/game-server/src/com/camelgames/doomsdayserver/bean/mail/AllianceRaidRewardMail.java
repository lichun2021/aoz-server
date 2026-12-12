package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceRaidReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_r_r_m")
public class AllianceRaidRewardMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceRaidReward);
    }

    public static transient String EntryTableName = "mail_alliance_raid_reward";

    private long warId;
    private int groupId;
    private long startTime;
    private long endTime;
    private boolean win;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.groupId = rs.getInt("group_id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.win = rs.getBoolean("win");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "group_id", "start_time", "end_time", "win" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.groupId, this.startTime, this.endTime, this.win };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceRaidReward ext = new ViewMailAllianceRaidReward();
        ext.group = this.groupId;
        ext.battleTime = (int) ((this.endTime - this.startTime) / 1000);
        ext.win = this.win;
        return ext;
    }

    public long getWarId() {
        return warId;
    }

    public int getGroupId() {
        return groupId;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public boolean isWin() {
        return win;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

}
