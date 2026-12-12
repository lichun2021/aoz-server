package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailKingdomMember;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailViceCitySetChief;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_v_c_s_c")
public class ViceCitySetChiefMail extends MailBasic {

    private static final long serialVersionUID = -6884505732244060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ViceCitySetChief);
    }

    public static transient String EntryTableName = "mail_vicecity_set_chief";

    private int gid;
    private List<Integer> buffs = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.gid = rs.getInt("gid");
        this.buffs = GameUtility.convertStringToList(rs.getString("buffs"), Integer.class);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "gid", "buffs" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                 this.gid, GameUtility.convertListToString(this.buffs) };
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

    public List<Integer> getBuffs() {
        return buffs;
    }

    public void setBuffs(List<Integer> buffs) {
        this.buffs = buffs;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailViceCitySetChief ext = new ViewMailViceCitySetChief();
        ext.gid = this.gid; 
        ext.buffs = this.buffs;
        return ext;
    }

}
