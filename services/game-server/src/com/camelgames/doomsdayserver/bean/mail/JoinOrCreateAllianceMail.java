package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailJoinOrCreateAlliance;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_join_create_a")
public class JoinOrCreateAllianceMail extends MailBasic {

    public static final long DEFAULT_TOPIC = 0;

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.JoinOrCreateAlliance);
    }

    public static transient String EntryTableName = "mail_join_or_create_alliance";

    private long allianceId;
    private String allianceShortName;
    private String allianceFullName;
    private String allianceFlag;
    private String allianceAnnounce;
    private int language;
    private boolean creator; // true:表示创建联盟, false:表示加入联盟

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.allianceFullName = rs.getString("alliance_full_name");
        this.allianceFlag = rs.getString("alliance_flag");
        this.allianceAnnounce = rs.getString("alliance_announce");
        this.language = rs.getInt("language");
        this.creator = rs.getBoolean("creator");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "alliance_short_name", "alliance_full_name",
                "alliance_flag", "alliance_announce", "language", "creator" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.allianceShortName, this.allianceFullName, this.allianceFlag, this.allianceAnnounce, this.language, this.creator };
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

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public String getAllianceFullName() {
        return allianceFullName;
    }

    public void setAllianceFullName(String allianceFullName) {
        this.allianceFullName = allianceFullName;
    }

    public String getAllianceFlag() {
        return allianceFlag;
    }

    public void setAllianceFlag(String allianceFlag) {
        this.allianceFlag = allianceFlag;
    }

    public boolean isCreator() {
        return creator;
    }

    public void setCreator(boolean creator) {
        this.creator = creator;
    }

    public String getAllianceAnnounce() {
        return allianceAnnounce;
    }

    public void setAllianceAnnounce(String allianceAnnounce) {
        this.allianceAnnounce = allianceAnnounce;
    }

    public int getLanguage() {
        return language;
    }

    public void setLanguage(int language) {
        this.language = language;
    }

    @Override
    public MessageBase getExtData() {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);

        ViewMailJoinOrCreateAlliance extData = new ViewMailJoinOrCreateAlliance();
        extData.shortName = alliance.getShortName();
        extData.name = alliance.getName();
        extData.creator = this.creator;
        return extData;
    }

    public boolean isValid() {
        if (!WorldAllianceManager.getInstance().hasAlliance(this.allianceId)) {
            return false;
        }
        if (this.allianceId != AllianceInfo.NO_ALLIANCE) {
            WorldAlliance a = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
            return a != null;
        }
        return false;
    }

}
