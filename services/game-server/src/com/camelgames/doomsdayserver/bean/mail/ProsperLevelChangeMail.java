package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ProsperConf;
import com.camelgames.doomsdayserver.configs.ProsperConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailProspelLevelChange;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "prosper_level_change")
public class ProsperLevelChangeMail extends MailBasic {

    private static final long serialVersionUID = 6415081516510578215L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ProsperLevelChange);
    }

    public static transient String EntryTableName = "mail_prosper_level_change";

    private int oldLevel;

    private int newLevel;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        oldLevel = rs.getInt("old_level");
        newLevel = rs.getInt("new_level");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "old_level", "new_level" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), oldLevel, newLevel };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailProspelLevelChange view = new ViewMailProspelLevelChange();
        view.oldLevel = oldLevel;
        view.newLevel = newLevel;
        ProsperConf oldConf = ProsperConfManager.instance.getConfByLevel(oldLevel);
        ProsperConf newConf = ProsperConfManager.instance.getConfByLevel(newLevel);
        
        view.oldEffectList = oldConf.getEffects();
        view.newEffectList = newConf.getEffects();
        return view;
    }

    public int getOldLevel() {
        return oldLevel;
    }

    public void setOldLevel(int oldLevel) {
        this.oldLevel = oldLevel;
    }

    public int getNewLevel() {
        return newLevel;
    }

    public void setNewLevel(int newLevel) {
        this.newLevel = newLevel;
    }
}
