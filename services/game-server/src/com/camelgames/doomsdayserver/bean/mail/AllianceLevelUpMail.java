package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceLevelUp;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_al_lv_up")
public class AllianceLevelUpMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = 8492637807412233776L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceLevelUp);
    }

    public static transient String EntryTableName = "mail_alliance_level_up";
    private int level;
    private int memberMaxCount;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.level = rs.getInt("level");
        this.memberMaxCount = rs.getInt("member_max_count");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "level","member_max_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), level,memberMaxCount };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceLevelUp view = new ViewMailAllianceLevelUp();
        view.level = level;
        view.memberMaxCount = memberMaxCount;
        return view;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
    
    public int getMemberMaxCount() {
        return memberMaxCount;
    }

    public void setMemberMaxCount(int memberMaxCount) {
        this.memberMaxCount = memberMaxCount;
    }

}
