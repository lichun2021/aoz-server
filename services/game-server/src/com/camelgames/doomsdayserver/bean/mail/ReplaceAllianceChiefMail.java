package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailReplaceAllianceChief;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "m_replace_chief")
public class ReplaceAllianceChiefMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ReplaceAllianceChief);
        ValidateTypes.add(MailType.ReplaceBanAllianceChief);
    }

    public static transient String EntryTableName = "mail_replace_chief";

    private long allianceId;
    private long oldChiefId;
    private long newChiefId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
        this.oldChiefId = rs.getLong("old_chief_id");
        this.newChiefId = rs.getLong("new_chief_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "old_chief_id", "new_chief_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.oldChiefId, this.newChiefId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getOldChiefId() {
        return oldChiefId;
    }

    public void setOldChiefId(long oldChiefId) {
        this.oldChiefId = oldChiefId;
    }

    public long getNewChiefId() {
        return newChiefId;
    }

    public void setNewChiefId(long newChiefId) {
        this.newChiefId = newChiefId;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailReplaceAllianceChief extData = new ViewMailReplaceAllianceChief();
        extData.promote = this.newChiefId == this.userId;
        return extData;
    }

}