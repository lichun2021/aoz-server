package com.camelgames.doomsdayserver.bean.mail.dungeon;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailInCitywarFinalRank;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "dungeon_rank")
public class DungeonExplorerRankMail extends MailBasic {

    private static final long serialVersionUID = 9117122608402297074L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.DungeonRankReward);
    }

    public static transient String EntryTableName = "mail_dungeon_explorer_rank_reward";

    private long activityId;
    private long score;
    private int rank;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.score = rs.getLong("score");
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

    public long getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailInCitywarFinalRank view = new ViewMailInCitywarFinalRank();
        view.score = (int) this.score;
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
