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
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossWarReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "c_w_reward_m")
public class CrossWarRewardMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossWarReward);
    }

    public static transient String EntryTableName = "mail_cross_war_reward";

    private long allianceId;
    private long declareId;
    private ViewAlliance attackerInfo;
    private ViewAlliance defenderInfo;
    private long winAllianceId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.declareId = rs.getLong("declare_id");
        try {
            JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("attacker_info").getBytes()));
            this.attackerInfo = unpacker.read(ViewAlliance.class);
            unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("defender_info").getBytes()));
            this.defenderInfo = unpacker.read(ViewAlliance.class);
        } catch (IOException e) {
            LoggerService.error("parse chat mail failed", e);
        }
        this.winAllianceId = rs.getLong("win_alliance_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "declare_id", "attacker_info", "defender_info",
                "win_alliance_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.declareId, this.attackerInfo == null ? null : this.attackerInfo.toString(), this.defenderInfo == null ? null : this.defenderInfo.toString(), this.winAllianceId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCrossWarReward ext = new ViewMailCrossWarReward();
        ext.win = this.allianceId == winAllianceId;
        if (this.allianceId == attackerInfo.id) {
            ext.serverId = defenderInfo.serverId;
            ext.allianceShortName = defenderInfo.shortName;
            ext.allianceName = defenderInfo.name;
        } else {
            ext.serverId = attackerInfo.serverId;
            ext.allianceShortName = attackerInfo.shortName;
            ext.allianceName = attackerInfo.name;
        }
        return ext;
    }

    @Override
    public boolean isValid() {
        if (this.attackerInfo == null || this.defenderInfo == null)
            return false;
        if (this.attackerInfo.id != this.allianceId && this.defenderInfo.id != this.allianceId)
            return false;
        if (this.attackerInfo.id != this.winAllianceId && this.defenderInfo.id != this.winAllianceId)
            return false;
        return true;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getDeclareId() {
        return declareId;
    }

    public ViewAlliance getAttackerInfo() {
        return attackerInfo;
    }

    public ViewAlliance getDefenderInfo() {
        return defenderInfo;
    }

    public long getWinAllianceId() {
        return winAllianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setDeclareId(long declareId) {
        this.declareId = declareId;
    }

    public void setAttackerInfo(ViewAlliance attackerInfo) {
        this.attackerInfo = attackerInfo;
    }

    public void setDefenderInfo(ViewAlliance defenderInfo) {
        this.defenderInfo = defenderInfo;
    }

    public void setWinAllianceId(long winAllianceId) {
        this.winAllianceId = winAllianceId;
    }

}
