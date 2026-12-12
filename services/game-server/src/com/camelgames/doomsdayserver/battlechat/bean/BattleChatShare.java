package com.camelgames.doomsdayserver.battlechat.bean;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "BattleChatShare_")
public final class BattleChatShare extends EntryObject implements SqlObject {

    private static final TypeReference<PvpMail> PVP_MAIL_TYPE = new TypeReference<PvpMail>() {
    };

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "battle_chat_share";

    private long id;
    private long senderId;
    private MailType mailType;
    private String mailData;
    private int sendTime;
    private byte[] data;
    private String giveFlower;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.senderId = rs.getLong("sender_id");
        this.mailType = IdEnum.get(MailType.class, rs.getInt("mail_type"));
        this.mailData = rs.getString("mail_data");
        this.sendTime = rs.getInt("send_time");
        String dataStr = rs.getString("data");
        try {
            BASE64Decoder decoder = new BASE64Decoder();
            data = decoder.decodeBuffer(dataStr);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.giveFlower = rs.getString("give_flower");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "sender_id", "mail_type", "mail_data", "send_time", "data", "give_flower" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        BASE64Encoder encoder = new BASE64Encoder();
        return new Object[] { this.id, this.senderId, this.mailType.id(), this.mailData, this.sendTime, this.data != null ? encoder.encode(this.data) : "", this.giveFlower };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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
        } else
            throw RPCExceptions.unknow("not support share mail type");
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    private static class ShareGiveFlower {
        public long score;
        public int rank;
    }

    private static final TypeReference<ShareGiveFlower> shareGiveFlower = new TypeReference<ShareGiveFlower>() {
    };

    public void setShareGiveFlower(ViewShareGiveFlower viewShareGiveFlower) {
        ShareGiveFlower share = new ShareGiveFlower();
        share.score = viewShareGiveFlower.score;
        share.rank = viewShareGiveFlower.rank;
        this.giveFlower = JSON.toJSONString(share);
    }

    public String getGiveFlower() {
        return giveFlower;
    }

    public ViewShareGiveFlower getViewShareGiveFlower() {
        ShareGiveFlower m = null;
        try {
            m = JSON.parseObject(this.giveFlower, shareGiveFlower);
        } catch (Exception e) {
            return null;
        }
        if (m == null) {
            return null;
        }
        ViewShareGiveFlower view = new ViewShareGiveFlower();
        view.score = m.score;
        view.rank = m.rank;
        return view;
    }

}