package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailKingdomViceCityOpen;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_kingdom_vicecity_open")
public class KingdomViceCityOpenMail extends MailBasic {

    private static final long serialVersionUID = 750252131422159236L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.KingdomWarOpen);
        ValidateTypes.add(MailType.ViceCityWarOpen);
    }

    public static transient String EntryTableName = "mail_kingdom_vicecity_open";

    private int startTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        startTime = rs.getInt("start_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content",  "start_time" ,"reward"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                 startTime ,GameUtility.convertListToString(this.reward)};
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailKingdomViceCityOpen view = new ViewMailKingdomViceCityOpen();
        view.startTime = startTime;
        return view;
    }

}
