package com.camelgames.doomsdayserver.bean.mail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossWarDeclare;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "c_w_d_m")
public class CrossWarDeclareMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossWarDeclare);
    }

    public static transient String EntryTableName = "mail_cross_war_declare";

    private long declareId;
    private ViewAlliance attackerInfo;
    private ViewAlliance defenderInfo;
    private boolean attack;
    private long declareTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.declareId = rs.getLong("declare_id");
        try {
            JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("attacker_info").getBytes()));
            this.attackerInfo = unpacker.read(ViewAlliance.class);
            unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("defender_info").getBytes()));
            this.defenderInfo = unpacker.read(ViewAlliance.class);
        } catch (IOException e) {
            LoggerService.error("parse mail_cross_war_declare failed", e);
        }

        this.attack = rs.getBoolean("attack");
        this.declareTime = rs.getLong("declare_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "declare_id", "attacker_info", "defender_info", "attack", "declare_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.declareId, this.attackerInfo == null ? null : this.attackerInfo.toString(), this.defenderInfo == null ? null : this.defenderInfo.toString(), this.attack, this.declareTime };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCrossWarDeclare ext = new ViewMailCrossWarDeclare();
        if (this.attack) {
            ext.serverId = defenderInfo.serverId;
            ext.allianceShortName = defenderInfo.shortName;
            ext.allianceName = defenderInfo.name;
        } else {
            ext.serverId = attackerInfo.serverId;
            ext.allianceShortName = attackerInfo.shortName;
            ext.allianceName = attackerInfo.name;
        }
        ext.attack = this.attack;
        ext.declareTime = (int) (this.declareTime / 1000);
        return ext;
    }

    public ViewAlliance getAttackerInfo() {
        return attackerInfo;
    }

    public ViewAlliance getDefenderInfo() {
        return defenderInfo;
    }

    public boolean isAttack() {
        return attack;
    }

    public long getDeclareTime() {
        return declareTime;
    }

    public void setAttackerInfo(ViewAlliance attackerInfo) {
        this.attackerInfo = attackerInfo;
    }

    public void setDefenderInfo(ViewAlliance defenderInfo) {
        this.defenderInfo = defenderInfo;
    }

    public void setAttack(boolean attack) {
        this.attack = attack;
    }

    public void setDeclareTime(long declareTime) {
        this.declareTime = declareTime;
    }

    public long getDeclareId() {
        return declareId;
    }

    public void setDeclareId(long declareId) {
        this.declareId = declareId;
    }

    @Override
    public boolean isValid() {
        return this.attackerInfo != null && this.defenderInfo != null;
    }

}