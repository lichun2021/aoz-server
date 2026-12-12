package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailInviteeLevelReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "i_l_r_m")
public class InviteeLevelRewardMail extends MailBasic {

    private static final long serialVersionUID = -4609482267665873294L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.InviteeLevelReward);
    }

    public static transient String EntryTableName = "mail_invitee_level";

    private String inviterName;
    private int level;
    private int inviterServerId;
    private boolean isPay;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        try {
            inviterName = rs.getString("inviter_name");
            level = rs.getInt("level");
            inviterServerId = rs.getInt("inviter_server_id");
            isPay = rs.getBoolean("is_pay");
        } catch (Exception e) {
            LoggerService.error("parse InviteRewardMail failed", e);
        }

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "inviter_name", "level", "inviter_server_id", "is_pay" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                inviterName, level, inviterServerId, isPay };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public String getInviterName() {
        return inviterName;
    }

    public void setInviterName(String inviterName) {
        this.inviterName = inviterName;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getInviterServerId() {
        return inviterServerId;
    }

    public void setInviterServerId(int inviterServerId) {
        this.inviterServerId = inviterServerId;
    }
    
    

    public boolean isPay() {
        return isPay;
    }

    public void setPay(boolean isPay) {
        this.isPay = isPay;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailInviteeLevelReward ext = new ViewMailInviteeLevelReward();
        ext.inviterName = inviterName;
        ext.level = level;
        ext.inviterServerId = inviterServerId;
        ext.isPay = isPay;
        return ext;
    }

}
