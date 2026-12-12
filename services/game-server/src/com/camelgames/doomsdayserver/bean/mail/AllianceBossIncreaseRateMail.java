package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossIncreaseRateMail;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@Deprecated
@CacheAnnotation(prefix = "mail_alliance_boss_increase_rate")
public class AllianceBossIncreaseRateMail  extends MailBasic {
    
    private static final long serialVersionUID = 4552123608402297075L;
    
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    
    public static transient String EntryTableName = "mail_alliance_boss_increase_rate";
    
    static {
        ValidateTypes.add(MailType.AllianceBossIncreaseRate);
    }

    private int increaseRate;

    public AllianceBossIncreaseRateMail() {

    }
    

    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.increaseRate = rs.getInt("increase_rate");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "increase_rate" };
    }
    
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                increaseRate };
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    @Override
    public MessageBase getExtData() {
        ViewAllianceBossIncreaseRateMail view = new ViewAllianceBossIncreaseRateMail();
        view.increaseRate = this.increaseRate;
        return view;
    }

    public int getIncreaseRate() {
        return increaseRate;
    }

    public void setIncreaseRate(int increaseRate) {
        this.increaseRate = increaseRate;
    }

}
