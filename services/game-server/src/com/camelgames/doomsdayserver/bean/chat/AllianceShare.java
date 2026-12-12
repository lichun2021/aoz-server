package com.camelgames.doomsdayserver.bean.chat;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.mail.CrossMineBattleMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "a_share", timeout = 3600)
public final class AllianceShare extends EntryObject implements SqlObject {

    private static final TypeReference<PvpMail> PVP_MAIL_TYPE = new TypeReference<PvpMail>() {
    };

    private static final TypeReference<SpyActiveMail> SPY_ACTIVE_MAIL_TYPE = new TypeReference<SpyActiveMail>() {
    };

    private static final TypeReference<CrossMineBattleMail> CROSS_MINE_BATTLE_MAIL_TYPE = new TypeReference<CrossMineBattleMail>() {
    };

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "alliance_share";

    private long id;
    private long allianceId;
    private long senderId;
    private MailType mailType;
    private String mailData;
    private int sendTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.senderId = rs.getLong("sender_id");
        this.mailType = IdEnum.get(MailType.class, rs.getInt("mail_type"));
        this.mailData = rs.getString("mail_data");
        this.sendTime = rs.getInt("send_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "sender_id", "mail_type", "mail_data", "send_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.senderId, this.mailType.id(), this.mailData, this.sendTime };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getSenderId() {
        return senderId;
    }

    public void setSenderId(long senderId) {
        this.senderId = senderId;
    }

    public MailType getMailType() {
        return mailType;
    }

    public void setMailType(MailType mailType) {
        this.mailType = mailType;
    }

    public String getMailData() {
        return mailData;
    }

    public void setMailData(String mailData) {
        this.mailData = mailData;
    }

    public int getSendTime() {
        return sendTime;
    }

    public void setSendTime(int sendTime) {
        this.sendTime = sendTime;
    }

    public void setData(MailBasic mail) {
        this.mailData = JSON.toJSONString(mail);
    }

    public MailBasic fromData() {
        if (this.mailType == MailType.Pvp) {
            return JSON.parseObject(this.mailData, PVP_MAIL_TYPE);
        } else if (this.mailType == MailType.SpyActive) {
            return JSON.parseObject(this.mailData, SPY_ACTIVE_MAIL_TYPE);
        } else if (this.mailType == MailType.CrossMineOccupyBattle || this.mailType == MailType.CrossMineRobBattle) {
            return JSON.parseObject(this.mailData, CROSS_MINE_BATTLE_MAIL_TYPE);
        } else
            throw RPCExceptions.unknow("not support share mail type");
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
