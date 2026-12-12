package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailHospitalFull;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "m_hf")
public class HospitalFullMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.HospitalFull);
    }

    public static transient String EntryTableName = "mail_hospital_full";

    private int capacity;
    private int woundedToDeath;
    private int massacreToDeath;
    private int heroWoundToDeath;

    

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.capacity = rs.getInt("capacity");
        this.woundedToDeath = rs.getInt("wounded_to_death");
        this.massacreToDeath = rs.getInt("massacre_to_death");
        this.heroWoundToDeath = rs.getInt("hero_wound_to_death");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "capacity", "wounded_to_death",
                "massacre_to_death" ,"hero_wound_to_death"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.capacity, this.woundedToDeath, massacreToDeath ,heroWoundToDeath};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getWoundedToDeath() {
        return woundedToDeath;
    }

    public void setWoundedToDeath(int woundedToDeath) {
        this.woundedToDeath = woundedToDeath;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailHospitalFull extData = new ViewMailHospitalFull();
        extData.woundedToDeath = this.woundedToDeath;
        if (this.massacreToDeath > 0) {
            extData.massacreToDeath = this.massacreToDeath;
            extData.massacreGid = SkillType.Massacre.id();
        }
        return extData;
    }

    public int getMassacreToDeath() {
        return massacreToDeath;
    }

    public void setMassacreToDeath(int massacreToDeath) {
        this.massacreToDeath = massacreToDeath;
    }
    
    public int getHeroWoundToDeath() {
        return heroWoundToDeath;
    }
    
    public void setHeroWoundToDeath(int heroWoundToDeath) {
        this.heroWoundToDeath = heroWoundToDeath;
    }
}