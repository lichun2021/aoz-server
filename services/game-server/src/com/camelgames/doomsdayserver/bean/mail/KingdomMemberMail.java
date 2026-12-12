package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailKingdomMember;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_k_m")
public class KingdomMemberMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.KingdomMember);
    }

    public static transient String EntryTableName = "mail_kingdom_member";

    private long kingId;
    private String kingName;
    private int gid;
    private List<Integer> buffs = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.kingId = rs.getLong("king_id");
        this.kingName = rs.getString("king_name");
        this.gid = rs.getInt("gid");
        this.buffs = GameUtility.convertStringToList(rs.getString("buffs"), Integer.class);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "king_id", "king_name", "gid", "buffs" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.kingId, this.kingName, this.gid, GameUtility.convertListToString(this.buffs) };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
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

    public List<Integer> getBuffs() {
        return buffs;
    }

    public void setBuffs(List<Integer> buffs) {
        this.buffs = buffs;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailKingdomMember ext = new ViewMailKingdomMember();
        ext.gid = this.gid; // gid 如果表示国王，就表示国王被盟主任命了， 如果表示其他职位，就表示被国王任命, 0表示解除
        ext.buffs = this.buffs;
        return ext;
    }

}
