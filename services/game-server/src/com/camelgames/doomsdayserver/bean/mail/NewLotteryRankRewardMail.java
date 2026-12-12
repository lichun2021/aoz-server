package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailNewLotteryRankReward;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "new_lottery_rank_reward_mail")
public class NewLotteryRankRewardMail extends MailBasic {
    private static final long serialVersionUID = 4552123608402297077L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    public static transient String EntryTableName = "mail_new_lottery_rank_reward";
    
    static {
        ValidateTypes.add(MailType.newLotteryLocalRankReward);
        ValidateTypes.add(MailType.newLotteryCrossRankReward);
    }
    
    private long activityId;
    private long rewardTime;
    private int category;
    private int boardRank;
    private String titleStr;
    private String contentStr;
    
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.rewardTime = rs.getLong("reward_time");
        this.category = rs.getInt("category");
        this.boardRank = rs.getInt("board_rank");
        this.titleStr = rs.getString("title_str");
        this.contentStr = rs.getString("content_str");
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward",
                "activity_id", "reward_time", "category", "board_rank", "title_str", "content_str"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, GameUtility.convertListToString(reward),
                activityId, rewardTime, category, boardRank, titleStr, contentStr};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailNewLotteryRankReward view = new ViewMailNewLotteryRankReward();
        view.category = category;
        view.rank = boardRank;
        view.title = titleStr;
        view.content = contentStr;
        return view;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long id) {
        activityId = id;
    }
    
    public long getRewardTime() {
        return rewardTime;
    }
    
    public void setRewardTime(long time) {
        rewardTime = time;
    }
    
    public int getCategory() {
        return category;
    }
    
    public void setCategory(int c) {
        category = c;
    }
    
    public int getBoardRank() {
        return boardRank;
    }
    
    public void setBoardRank(int r) {
        boardRank = r;
    }
    
    public void setTitleStr(String s) {
        titleStr = s;
    }
    
    public void setContentStr(String s) {
        contentStr = s;
    }
}
