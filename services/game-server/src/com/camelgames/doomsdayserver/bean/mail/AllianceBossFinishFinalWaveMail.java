package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossFinishFinalWaveMail;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "alliance_boss_finish_final_mail")
public class AllianceBossFinishFinalWaveMail  extends MailBasic {
    
    private static final long serialVersionUID = 9117988608402297075L;
    
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    
    public static transient String EntryTableName = "mail_alliance_boss_finish_final_wave";
    
    static {
        ValidateTypes.add(MailType.AllianceBossFinishFinalWave);
    }

    private String allianceName;
    private String allianceShortName;

    public AllianceBossFinishFinalWaveMail() {

    }
    
    public AllianceBossFinishFinalWaveMail(String allianceName, String allianceShortName) {
        this.allianceName = allianceName;
        this.allianceShortName = allianceShortName;
    }
    
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allianceName = rs.getString("alliance_name");
        this.allianceShortName = rs.getString("alliance_short_name");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "alliance_name", "alliance_short_name" };
    }
    
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                allianceName, allianceShortName };
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    @Override
    public MessageBase getExtData() {
        ViewAllianceBossFinishFinalWaveMail view = new ViewAllianceBossFinishFinalWaveMail();
        view.allianceName = this.allianceName;
        view.allianceShortName = this.allianceShortName;
        return view;
    }

    public String getAllianceName() {
        return allianceName;
    }

    public void setAllianceName(String allianceName) {
        this.allianceName = allianceName;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }
    
}
