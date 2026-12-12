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

@CacheAnnotation(prefix = "mail_al_bs_r")
public class AllianceBossRankMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = -3326487482995091793L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceBossRank);
    }

    public static transient String EntryTableName = "mail_alliance_boss_rank";

    private long allianceId;
    private int rank;
    private int wave;
    private int score;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.rank = rs.getInt("rank");
        this.wave = rs.getInt("wave");
        this.score = rs.getInt("score");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "`rank`", "wave",
                "score" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), allianceId, rank, wave, score };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceBossCommon ext = new ViewMailAllianceBossCommon();
        ext.rank = rank;
        return ext;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getRank() {
        return rank;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public void setSuccessWave(int wave) {
        this.wave = wave;
    }

    public void setScore(int score) {
        this.score = score;

    }

}
