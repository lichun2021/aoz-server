package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_flag_server")
public class RoyalWarFlagServer extends RoyalWarScoreFlag {
    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "royal_war_flag_server";

    private int prepareMail; // 准备期邮件
    private int start1Mail; // 第一场开始邮件
    private int start2Mail; // 第二场开始邮件
    private int start3Mail; // 第三场开始邮件
    private int fightFinish; // 战斗结束邮件
    private int settle; // 补发奖励


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.prepareMail = rs.getInt("prepare_mail");
        this.start1Mail = rs.getInt("start_mail1");
        this.start2Mail = rs.getInt("start_mail2");
        this.start3Mail = rs.getInt("start_mail3");
        this.fightFinish = rs.getInt("finish_mail");
        this.settle = rs.getInt("settle");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "server_id", "war_id", "fight1_score1", "fight1_score2", "fight1_score3", "fight2_score1", "fight2_score2", "fight2_score3", "fight3_score1", "fight3_score2",
                "fight3_score3", "prepare_mail", "start_mail1", "start_mail2", "start_mail3", "finish_mail", "settle" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.serverId, this.warId, this.fight1Score1, this.fight1Score2, this.fight1Score3, this.fight2Score1, this.fight2Score2, this.fight2Score3, this.fight3Score1,
                this.fight3Score2, this.fight3Score3, this.prepareMail, this.start1Mail, this.start2Mail, this.start3Mail, this.fightFinish, this.settle };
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
        return new String[] { "fight1_score1", "fight1_score2", "fight1_score3", "fight2_score1", "fight2_score2", "fight2_score3", "fight3_score1", "fight3_score2", "fight3_score3" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getPrepareMail() {
        return prepareMail;
    }

    public void setPrepareMail(int prepareMail) {
        this.prepareMail = prepareMail;
    }

    public int getStart1Mail() {
        return start1Mail;
    }

    public void setStart1Mail(int start1Mail) {
        this.start1Mail = start1Mail;
    }

    public int getStart2Mail() {
        return start2Mail;
    }

    public void setStart2Mail(int start2Mail) {
        this.start2Mail = start2Mail;
    }

    public int getStart3Mail() {
        return start3Mail;
    }

    public void setStart3Mail(int start3Mail) {
        this.start3Mail = start3Mail;
    }

    public int getFightFinish() {
        return fightFinish;
    }

    public void setFightFinish(int fightFinish) {
        this.fightFinish = fightFinish;
    }

    public int getSettle() {
        return settle;
    }

    public void setSettle(int settle) {
        this.settle = settle;
    }
}
