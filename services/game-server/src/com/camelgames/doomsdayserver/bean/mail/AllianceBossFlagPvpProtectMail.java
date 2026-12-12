package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_al_b_pvp_pr")
public class AllianceBossFlagPvpProtectMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = -1658483732950783737L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceBossPVPProtected);
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
    }

    public static transient String EntryTableName = "mail_alliance_flag_pvp_protect";


    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content","reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ",")};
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
