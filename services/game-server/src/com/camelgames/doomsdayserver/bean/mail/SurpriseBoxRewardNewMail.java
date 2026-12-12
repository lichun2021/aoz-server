package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "surprise_box_new_mail")
public class SurpriseBoxRewardNewMail extends MailBasic {


    private static final long serialVersionUID = -3640133307270862609L;
    public static transient List<GameEnums.MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(GameEnums.MailType.SurpriseBoxRewardNewMail);
    }

    public static transient String EntryTableName = "surprise_box_new_mail";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward)};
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
