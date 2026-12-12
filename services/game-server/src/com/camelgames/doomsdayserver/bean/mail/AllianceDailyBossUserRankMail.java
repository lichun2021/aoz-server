package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceDailyBossUserRank;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "mail_ald_bs_u_r")
public class AllianceDailyBossUserRankMail extends MailBasic {

    private static final long serialVersionUID = 3898153505484081188L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceDailyBossUserRank);
    }

    public static transient String EntryTableName = "mail_alliance_daily_boss_user_rank";

    private int rank;
    private int damage;
    private int damageThreshold;
    private boolean win;
    private int gid;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.rank = rs.getInt("rank");
        this.damage = rs.getInt("damage");
        this.damageThreshold = rs.getInt("damage_threshold");
        this.win = rs.getBoolean("win");
        this.gid = rs.getInt("gid");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "`rank`", "damage",
                "damage_threshold", "win", "gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), rank, damage,
                damageThreshold, win,
                gid };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceDailyBossUserRank ext = new ViewMailAllianceDailyBossUserRank();
        ext.rank = rank;
        ext.damage = damageThreshold;
        ext.win = win;
        ext.gid = this.gid;
        return ext;
    }

    public void setRank(int index) {
        this.rank = index;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public int getDamageThreshold() {
        return damageThreshold;
    }

    public void setDamageThreshold(int damageThreshold) {
        this.damageThreshold = damageThreshold;
    }

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public int getRank() {
        return rank;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

}
