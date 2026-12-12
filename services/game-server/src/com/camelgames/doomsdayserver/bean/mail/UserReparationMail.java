package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailReparation;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "u_re_m")
public class UserReparationMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.UserReparation);
    }

    public static transient String EntryTableName = "mail_user_reparation";

    private String attackerName;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.attackerName = rs.getString("attacker_name");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward","attacker_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),this.attackerName };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

	public String getAttackerName() {
		return attackerName;
	}

	public void setAttacker_name(String attackerName) {
		this.attackerName = attackerName;
	}

	@Override
    public MessageBase getExtData() {
		ViewMailReparation ext = new ViewMailReparation();
        ext.attackerName = this.attackerName;
        return ext;
    }
}
