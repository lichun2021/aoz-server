package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.IconStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailUserIcon;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "u_i_m")
public class UserIconMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.UserIcon);
    }

    public static transient String EntryTableName = "mail_user_icon";

    private IconStatus status;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.status = IdEnum.get(IconStatus.class, rs.getInt("status"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.status.id() };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public IconStatus getStatus() {
        return status;
    }

    public void setStatus(IconStatus status) {
        this.status = status;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailUserIcon ext = new ViewMailUserIcon();
        ext.status = this.status.id();

        return ext;
    }

}
