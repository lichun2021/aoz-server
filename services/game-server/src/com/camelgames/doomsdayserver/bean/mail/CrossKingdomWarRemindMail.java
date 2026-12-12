package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossKingdomWarRemind;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_ckwremind")
public class CrossKingdomWarRemindMail extends MailBasic {

    public static final long DEFAULT_TOPIC = 0;

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossKingdomWarRemind);
    }

    public static transient String EntryTableName = "mail_cross_kingdom_war_remind";

    private long warId;
    private int attackServerId;
    private int defendServerId;
    private String attackStr = "";
    private String defendStr = "";
    private int warTime;
    private String attackAlliStr = "";
    private String defendAlliStr = "";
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
        this.attackAlliStr = rs.getString("attack_alli_str");
        this.defendAlliStr = rs.getString("defend_alli_str");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "attack_server_id", "defend_server_id", "attack_str",
                "defend_str", "war_time", "attack_alli_str", "defend_alli_str", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.attackServerId, this.defendServerId, this.attackStr, this.defendStr, this.warTime, this.attackAlliStr, this.defendAlliStr, this.serverId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCrossKingdomWarRemind ext = new ViewMailCrossKingdomWarRemind();
        if (this.serverId == this.attackServerId) {
            ext.attack = true;
            ext.serverStr = this.defendStr;
            ext.joinAlliStr = this.defendAlliStr;
        } else {
            ext.attack = false;
            ext.serverStr = this.attackStr;
            ext.joinAlliStr = this.attackAlliStr;
        }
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

    public CrossKingdomWarRemindMail setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public CrossKingdomWarRemindMail setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
        return this;
    }

    public CrossKingdomWarRemindMail setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
        return this;
    }

    public CrossKingdomWarRemindMail setAttackStr(String attackStr) {
        this.attackStr = attackStr;
        return this;
    }

    public CrossKingdomWarRemindMail setDefendStr(String defendStr) {
        this.defendStr = defendStr;
        return this;
    }

    public CrossKingdomWarRemindMail setWarTime(int warTime) {
        this.warTime = warTime;
        return this;
    }

    public String getAttackAlliStr() {
        return attackAlliStr;
    }

    public String getDefendAlliStr() {
        return defendAlliStr;
    }

    public CrossKingdomWarRemindMail setAttackAlliStr(String attackAlliStr) {
        this.attackAlliStr = attackAlliStr;
        return this;
    }

    public CrossKingdomWarRemindMail setDefendAlliStr(String defendAlliStr) {
        this.defendAlliStr = defendAlliStr;
        return this;
    }

    public int getServerId() {
        return serverId;
    }

    public CrossKingdomWarRemindMail setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

}
