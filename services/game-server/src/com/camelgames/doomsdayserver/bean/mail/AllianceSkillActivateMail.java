package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliSkillActivateExt;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;
@CacheAnnotation(prefix = "mail_askill_act")
public class AllianceSkillActivateMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = -8813789569960395417L;
    public static transient String EntryTableName = "mail_alli_skill_act";
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliSkillAct);
    }
    private String leaderName;
    private int skillGid;
    private int level;
    private int targetGid;
    private String dname = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        leaderName = rs.getString("leader_name");
        skillGid = rs.getInt("skill_gid");
        level = rs.getInt("level");
        targetGid = rs.getInt("target_gid");
        dname = rs.getString("dname");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "leader_name", "skill_gid", "level", "target_gid", "dname" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), leaderName, skillGid, level, targetGid, this.dname };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliSkillActivateExt extr = new ViewMailAlliSkillActivateExt();
        extr.name = this.leaderName;
        extr.gid = this.skillGid;
        extr.level = this.level;
        extr.targetGid = this.targetGid;
        extr.dname = this.dname;
        return extr;
    }

    public String getLeaderName() {
        return leaderName;
    }

    public void setLeaderName(String leaderName) {
        this.leaderName = leaderName;
    }

    public int getSkillGid() {
        return skillGid;
    }

    public void setSkillGid(int skillGid) {
        this.skillGid = skillGid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getTargetGid() {
        return targetGid;
    }

    public void setTargetGid(int targetGid) {
        this.targetGid = targetGid;
    }

    public String getDname() {
        return dname;
    }

    public void setDname(String dname) {
        this.dname = dname;
    }

}
