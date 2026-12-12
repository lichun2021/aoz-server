package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceBossCommon;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_al_b_open")
public class AllianceBossOpenMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = 8492637807417233776L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceBossOpen);
    }

    public static transient String EntryTableName = "mail_alliance_boss_open";
    // 0:开启邮件,1:未开启
    private int type;
    private String openUser;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.type = rs.getInt("type");
        this.openUser = rs.getString("open_user");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "type", "open_user" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), type, openUser };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceBossCommon common = new ViewMailAllianceBossCommon();
        common.type = type;
        if (StringUtils.isNotBlank(openUser)) {
            common.openUserName = openUser;
        }
        return common;
    }

    public void markBossUnopen() {
        this.type = 1;

    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void markBossOpen() {
        this.type = 0;

    }

    public void markBossMainCityDestroy() {
        this.type = 2;
    }

    public void setOpenName(String opennerName) {
        this.openUser = opennerName;
    }

}
