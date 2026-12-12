package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceAppointmentAndLiftOffice;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_alli_officer")
public class AllianceAppointmentAndLiftOfficeMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = 5877303699445532024L;

    public static final long DEFAULT_TOPIC = 0;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceAppointmentOffice);
    }

    public static transient String EntryTableName = "mail_alliance_officer";

    private long allianceId;
    private int officerGid;
    private boolean appointment; // true:表示创建任命, false:表示加入解除
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.officerGid = rs.getInt("officer_gid");
        this.appointment = rs.getBoolean("appointment");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "officer_gid", "appointment"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.officerGid, this.appointment };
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

  

    public int getOfficerGid() {
        return officerGid;
    }

    public void setOfficerGid(int officerGid) {
        this.officerGid = officerGid;
    }

    public boolean isAppointment() {
        return appointment;
    }

    public void setAppointment(boolean appointment) {
        this.appointment = appointment;
    }

    @Override
    public MessageBase getExtData() {

        ViewMailAllianceAppointmentAndLiftOffice extData = new ViewMailAllianceAppointmentAndLiftOffice();
        extData.officerGid = this.officerGid;    
        extData.appointment =this.appointment;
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
