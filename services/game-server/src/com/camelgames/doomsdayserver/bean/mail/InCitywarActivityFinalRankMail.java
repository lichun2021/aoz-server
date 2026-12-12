package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailInCitywarFinalRank;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "incitywar_final_rank")
public class InCitywarActivityFinalRankMail extends MailBasic {

    private static final long serialVersionUID = 9117122608402297074L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.InCitywarActivityFinalRank);
        ValidateTypes.add(MailType.InCityWarActivityTop10);
    }

    public static transient String EntryTableName = "mail_incity_war_activity_final_rank";

    private long activityId;
    private int score;
    private int rank;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.score = rs.getInt("score");
        this.activityId = rs.getLong("activity_id");
        this.rank = rs.getInt("user_rank");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "score", "user_rank",
                "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                score, rank, activityId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailInCitywarFinalRank view = new ViewMailInCitywarFinalRank();
        view.score = this.score;
        view.rank = this.rank;
        return view;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

}
