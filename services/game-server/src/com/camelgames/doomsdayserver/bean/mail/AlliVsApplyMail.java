package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliVsApply;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_avs_j")
public class AlliVsApplyMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliVsApply);
    }

    public static transient String EntryTableName = "mail_allivs_apply";

    private long warId;
    private long allianceId;
    private int warIndex;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.warIndex = rs.getInt("war_index");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "alliance_id", "war_index" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.allianceId, this.warIndex };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliVsApply ext = new ViewMailAlliVsApply();
        ext.warIndex = this.warIndex;
        return ext;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public AlliVsApplyMail setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public long getWarId() {
        return warId;
    }

    public AlliVsApplyMail setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public int getWarIndex() {
        return warIndex;
    }

    public AlliVsApplyMail setWarIndex(int warIndex) {
        this.warIndex = warIndex;
        return this;
    }

}
