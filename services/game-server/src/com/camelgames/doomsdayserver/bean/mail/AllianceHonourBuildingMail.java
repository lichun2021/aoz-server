package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceHonourBuilding;
import com.camelgames.doomsdayserver.GameEnums.AllianceHonourBuildingMailType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_a_honour_bd")
public class AllianceHonourBuildingMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    
    static {
        ValidateTypes.add(MailType.AllianceHonourBuilding);
    }
    
    public static transient String EntryTableName = "mail_alliance_honour_building";

    private long allianceId;
    private int gid;
    private int duration;
    private int textType;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.gid = rs.getInt("gid");
        this.duration = rs.getInt("duration");
        this.textType = rs.getInt("text_type");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", 
                "reward", "alliance_id", "gid", "duration", "text_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.gid, this.duration, this.textType };
    }
    
    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getTextType() {
        return textType;
    }

    public void setTextType(int textType) {
        this.textType = textType;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceHonourBuilding extData = new ViewMailAllianceHonourBuilding();
        extData.gid = this.gid;
        extData.textType = this.textType;
        if (textType == AllianceHonourBuildingMailType.Reward.id()) {
            extData.duration = this.duration;
        }
        return extData;
    }

}
