package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceChangeName;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_acname")
public class AllianceChangeNameMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceChangeName);
    }

    public static transient String EntryTableName = "mail_alliance_change_name";

    private long allianceId;
    private long chiefId;
    private String chiefName;
    private String fullName;
    private String shortName;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
        this.chiefId = rs.getLong("chief_id");
        this.chiefName = rs.getString("chief_name");
        this.fullName = rs.getString("full_name");
        this.shortName = rs.getString("short_name");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "chief_id", "chief_name", "full_name", "short_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.chiefId, this.chiefName, this.fullName, this.shortName };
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

    public String getChiefName() {
        return chiefName;
    }

    public void setChiefName(String chiefName) {
        this.chiefName = chiefName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceChangeName ext = new ViewMailAllianceChangeName();
        ext.cheifName = this.chiefName;
        ext.fullName = this.fullName;
        ext.shortName = this.shortName;
        return ext;
    }

}
