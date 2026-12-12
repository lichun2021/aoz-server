package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailActivityMonsterKilled;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "act_bk_m")
public class ActivityMonsterKilledMail extends MailBasic {
    private static final long serialVersionUID = 1477532152854576720L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ActivityMonsterKilled);
    }

    public static transient String EntryTableName = "mail_activity_monster_killed";

    private boolean hasAlliance;
    private int monsterGid;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.hasAlliance = rs.getBoolean("has_alliance");
        this.monsterGid = rs.getInt("monster_gid");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "has_alliance", "monster_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), hasAlliance, monsterGid };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailActivityMonsterKilled extr = new ViewMailActivityMonsterKilled();
        extr.allianceId = hasAlliance ? 1L : 0;
        extr.gid = monsterGid;
        return extr;
    }

    public void setHasAlliance(boolean hasAlliance2) {
        this.hasAlliance = hasAlliance2;
    }

    public int getMonsterGid() {
        return monsterGid;
    }

    public void setMonsterGid(int monsterGid) {
        this.monsterGid = monsterGid;
    }
    
    
}
