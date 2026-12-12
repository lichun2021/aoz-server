package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceRaidOpen;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "a_r_o_m")
public class AllianceRaidOpenMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceRaidOpen);
    }

    public static transient String EntryTableName = "mail_alliance_raid_open";

    private long warId;
    private int groupId;
    private String openUser;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.groupId = rs.getInt("group_id");
        this.openUser = rs.getString("open_user");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "group_id", "open_user" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.groupId, this.openUser };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceRaidOpen ext = new ViewMailAllianceRaidOpen();
        ext.group = this.groupId;
        ext.openUser = this.openUser;
        return ext;
    }

    public long getWarId() {
        return warId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getOpenUser() {
        return openUser;
    }

    public AllianceRaidOpenMail setOpenUser(String openUser) {
        this.openUser = openUser;
        return this;
    }

}
