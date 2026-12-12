package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "mail_h_a_c_")
public class HeroSuperAttriCrystalMail extends MailBasic {

    private static final long serialVersionUID = -6828408265130468796L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.HeroSuperAttriCrystal);
    }
    
    public static transient String EntryTableName = "mail_hero_super_attri_crystal";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward)};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        return null;
    }

}
