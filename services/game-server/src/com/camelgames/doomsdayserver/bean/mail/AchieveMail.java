package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAchieve;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_achieve")
public class AchieveMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.Achieve);
    }

    public static transient String EntryTableName = "mail_achieve";

    private int gid;
    private int star;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.gid = rs.getInt("gid");
        this.star = rs.getInt("star");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "gid", "star" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.gid,
                this.star };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewAchieve ext = new ViewAchieve();
        ext.gid = this.gid;
        ext.star = this.star;
        return ext;
    }

    public int getGid() {
        return gid;
    }

    public int getStar() {
        return star;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setStar(int star) {
        this.star = star;
    }

}
