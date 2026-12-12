package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliBattleAppointment;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_alli_battle_appointment")
public class AlliBattleAppointmentMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliBattleAppointment);
    }

    public static transient String EntryTableName = "mail_alli_battle_appointment";

    private long warId;
    private String atk = "";
    private String def = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.atk = rs.getString("atk");
        this.def = rs.getString("def");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "atk", "def" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.atk, this.def };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliBattleAppointment extData = new ViewMailAlliBattleAppointment();
        extData.warId = this.warId;
        extData.atk = this.atk;
        extData.def = this.def;
        return extData;
    }

    @Override
    public boolean isValid() {
        return true;
    }

    public long getWarId() {
        return warId;
    }

    public String getAtk() {
        return atk;
    }

    public String getDef() {
        return def;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setAtk(String atk) {
        this.atk = atk;
    }

    public void setDef(String def) {
        this.def = def;
    }

}
