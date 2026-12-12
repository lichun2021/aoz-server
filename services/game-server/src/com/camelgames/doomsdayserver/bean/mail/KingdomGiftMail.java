package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailKingdomGift;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_k_g")
public class KingdomGiftMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.KingdomGift);
    }

    public static transient String EntryTableName = "mail_kingdom_gift";

    private long kingId;
    private String kingName;
    private int giftGid;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.kingId = rs.getLong("king_id");
        this.kingName = rs.getString("king_name");
        this.giftGid = rs.getInt("gift_gid");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "king_id", "king_name", "gift_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.kingId, this.kingName, this.giftGid };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getKingId() {
        return kingId;
    }

    public void setKingId(long kingId) {
        this.kingId = kingId;
    }

    public String getKingName() {
        return kingName;
    }

    public void setKingName(String kingName) {
        this.kingName = kingName;
    }

    public int getGiftGid() {
        return giftGid;
    }

    public void setGiftGid(int giftGid) {
        this.giftGid = giftGid;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailKingdomGift ext = new ViewMailKingdomGift();
        ext.gid = this.giftGid;
        return ext;
    }

}