package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossKingdomWarDeclare;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_ckwdeclare")
public class CrossKingdomWarDeclareMail extends MailBasic {

    public static final long DEFAULT_TOPIC = 0;

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossKingdomWarDeclare);
    }

    public static transient String EntryTableName = "mail_cross_kingdom_war_declare";

    private long warId;
    private int attackServerId;
    private int defendServerId;
    private String attackStr = "";
    private String defendStr = "";
    private int warTime;
    private int serverId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.attackStr = rs.getString("attack_str");
        this.defendStr = rs.getString("defend_str");
        this.warTime = rs.getInt("war_time");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "attack_server_id", "defend_server_id", "attack_str",
                "defend_str", "war_time", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.attackServerId, this.defendServerId, this.attackStr, this.defendStr, this.warTime, this.serverId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCrossKingdomWarDeclare ext = new ViewMailCrossKingdomWarDeclare();
        if (this.serverId == this.attackServerId) {
            ext.attack = true;
            ext.serverStr = this.defendStr;
        } else {
            ext.attack = false;
            ext.serverStr = this.attackStr;
        }
        ext.declareTime = this.warTime;
        return ext;
    }

    public long getWarId() {
        return warId;
    }

    public int getAttackServerId() {
        return attackServerId;
    }

    public int getDefendServerId() {
        return defendServerId;
    }

    public String getAttackStr() {
        return attackStr;
    }

    public String getDefendStr() {
        return defendStr;
    }

    public int getWarTime() {
        return warTime;
    }

    public CrossKingdomWarDeclareMail setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public CrossKingdomWarDeclareMail setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
        return this;
    }

    public CrossKingdomWarDeclareMail setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
        return this;
    }

    public CrossKingdomWarDeclareMail setAttackStr(String attackStr) {
        this.attackStr = attackStr;
        return this;
    }

    public CrossKingdomWarDeclareMail setDefendStr(String defendStr) {
        this.defendStr = defendStr;
        return this;
    }

    public CrossKingdomWarDeclareMail setWarTime(int warTime) {
        this.warTime = warTime;
        return this;
    }

    public int getServerId() {
        return serverId;
    }

    public CrossKingdomWarDeclareMail setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

}
