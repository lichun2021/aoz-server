package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailKingdomCrown;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_k_c")
public class KingdomCrownMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.KingdomCrown);
    }

    public static transient String EntryTableName = "mail_kingdom_crown";

    private long allianceId;
    private String allianceFullName;
    private String allianceShortName;
    private boolean lost;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceId = rs.getLong("alliance_id");
        this.allianceFullName = rs.getString("alliance_full_name");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.lost = rs.getBoolean("lost");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "alliance_full_name", "alliance_short_name", "lost" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.allianceFullName, this.allianceShortName, this.lost };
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

    public String getFullName() {
        return allianceFullName;
    }

    public String getAllianceFullName() {
        return allianceFullName;
    }

    public void setAllianceFullName(String allianceFullName) {
        this.allianceFullName = allianceFullName;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }

    public boolean isLost() {
        return lost;
    }

    public void setLost(boolean lost) {
        this.lost = lost;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailKingdomCrown ext = new ViewMailKingdomCrown();

        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.allianceId);
        if (worldAlliance == null) {
            ext.allianceFullName = this.allianceFullName;
            ext.allianceShortName = this.allianceShortName;
        } else {
            ext.allianceFullName = worldAlliance.getName();
            ext.allianceShortName = worldAlliance.getShortName();
        }
        ext.lost = this.lost;

        return ext;
    }

}
