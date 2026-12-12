package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailChangeNameSystem;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_change_name_sys")
public class ChangeNameSystemMail extends MailBasic {

    private static final long serialVersionUID = 9117122608402297075L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    public static transient String EntryTableName = "mail_change_name_sys";

    static {
        ValidateTypes.add(MailType.ChangeNameSys);
    }

    private String oldName;
    private String newName;

    public ChangeNameSystemMail() {

    }

    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.oldName = rs.getString("old_name");
        this.newName = rs.getString("new_name");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content",
                "reward", "old_name", "new_name" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId,
                GameUtility.convertListToString(this.reward), oldName, newName };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailChangeNameSystem view = new ViewMailChangeNameSystem();
        view.oldName = oldName;
        view.newName = newName;
        return view;
    }

    public String getOldName() {
        return oldName;
    }
    
    public void setOldName(String oldName) {
        this.oldName = oldName;
    }
    
    public String getNewName() {
        return newName;
    }
    
    public void setNewName(String newName) {
        this.newName = newName;
    }
}
