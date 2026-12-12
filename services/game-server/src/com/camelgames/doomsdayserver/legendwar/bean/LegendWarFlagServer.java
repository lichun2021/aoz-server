package com.camelgames.doomsdayserver.legendwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "legend_war_flag_server")
public class LegendWarFlagServer extends LegendWarFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "legend_war_flag_server";

    private int activeMail;
    private int score1Mail;
    private int score2Mail;
    private int score3Mail;
    private int score4Mail;
    private int rewardMail;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activeMail = rs.getInt("active_mail");
        this.score1Mail = rs.getInt("score1_mail");
        this.score2Mail = rs.getInt("score2_mail");
        this.score3Mail = rs.getInt("score3_mail");
        this.score4Mail = rs.getInt("score4_mail");
        this.rewardMail = rs.getInt("reward_mail");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "server_id", "war_id", "score1", "score2", "score3", "score4", "active_mail", "score1_mail", "score2_mail", "score3_mail", "score4_mail", "reward_mail" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.serverId, this.warId, this.score1, this.score2, this.score3, this.score4, this.activeMail, this.score1Mail, this.score2Mail, this.score3Mail,
                this.score4Mail, this.rewardMail };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "war_id" };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.warId };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "score1", "score2", "score3", "score4", "active_mail", "score1_mail", "score2_mail", "score3_mail", "score4_mail", "reward_mail" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getActiveMail() {
        return activeMail;
    }

    public void setActiveMail(int activeMail) {
        this.activeMail = activeMail;
    }

    public int getScore1Mail() {
        return score1Mail;
    }

    public int getScore2Mail() {
        return score2Mail;
    }

    public int getScore3Mail() {
        return score3Mail;
    }

    public int getScore4Mail() {
        return score4Mail;
    }

    public int getRewardMail() {
        return rewardMail;
    }

    public void setScore1Mail(int score1Mail) {
        this.score1Mail = score1Mail;
    }

    public void setScore2Mail(int score2Mail) {
        this.score2Mail = score2Mail;
    }

    public void setScore3Mail(int score3Mail) {
        this.score3Mail = score3Mail;
    }

    public void setScore4Mail(int score4Mail) {
        this.score4Mail = score4Mail;
    }

    public void setRewardMail(int rewardMail) {
        this.rewardMail = rewardMail;
    }

}
