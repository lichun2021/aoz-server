package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceDailyBigBoss;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_alliance_daily_big_boss_")
public class AllianceDailyBigBossMail extends MailBasic {

    private static final long serialVersionUID = 1L;

    public static transient List<GameEnums.MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(GameEnums.MailType.AllianceDailyBigBoss);
    }

    public static transient String EntryTableName = "mail_alliance_daily_big_boss";

    private int rank;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.rank = rs.getInt("rank");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "`rank`"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), rank};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceDailyBigBoss ext = new ViewMailAllianceDailyBigBoss();
        ext.rank = this.rank;
        return ext;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

}
