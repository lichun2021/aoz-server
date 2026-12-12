package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceBossUserScore;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_a_b_us")
public class AllianceBossUserScoreMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = -3326487482995091793L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceBossUserScore);
    }

    public static transient String EntryTableName = "mail_alliance_boss_user_score";

    private long allianceId;
    private int allianceScore;
    private int wave;
    private int score;
    private int closeType;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.allianceScore = rs.getInt("alliance_score");
        this.wave = rs.getInt("wave");
        this.score = rs.getInt("score");
        this.closeType = rs.getInt("close_type");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "alliance_score", "wave", "score", "close_type" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), allianceId, allianceScore, wave, score, closeType };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceBossUserScore ext = new ViewMailAllianceBossUserScore();
        ext.allianceScore = allianceScore;
        ext.wave = wave;
        ext.score = score;
        ext.closeType = closeType;
        return ext;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setSuccessWave(int wave) {
        this.wave = wave;
    }

    public void setScore(int score) {
        this.score = score;

    }

    public int getAllianceScore() {
        return allianceScore;
    }

    public void setAllianceScore(int allianceScore) {
        this.allianceScore = allianceScore;
    }

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public int getScore() {
        return score;
    }


    public void setCloseType(int closeType) {
        this.closeType = closeType;
    }
    
    

}
