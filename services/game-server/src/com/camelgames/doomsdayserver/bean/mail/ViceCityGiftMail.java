package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailViceCityGift;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_v_c_g")
public class ViceCityGiftMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644020528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ViceCityGift);
    }

    public static transient String EntryTableName = "mail_vicecity_gift";

    private long chiefId;
    private String chiefName;
    private int giftGid;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.chiefId = rs.getLong("chief_id");
        this.chiefName = rs.getString("chief_name");
        this.giftGid = rs.getInt("gift_gid");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "chief_id", "chief_name", "gift_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.chiefId, this.chiefName, this.giftGid };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    public String getChiefName() {
        return chiefName;
    }

    public void setChiefName(String chiefName) {
        this.chiefName = chiefName;
    }

    public int getGiftGid() {
        return giftGid;
    }

    public void setGiftGid(int giftGid) {
        this.giftGid = giftGid;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailViceCityGift ext = new ViewMailViceCityGift();
        ext.gid = this.giftGid;
        ext.chiefName = this.chiefName;
        return ext;
    }

}